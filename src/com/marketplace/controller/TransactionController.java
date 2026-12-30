package com.marketplace.controller;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.sql.Timestamp;

import com.marketplace.database.DatabaseConnection;
import com.marketplace.exception.InsufficientBalanceException;
import com.marketplace.exception.InsufficientPointsException;
import com.marketplace.exception.InvalidInputException;
import com.marketplace.model.MarketplaceItem;
import com.marketplace.model.RewardLog;
import com.marketplace.model.Transaction;
import com.marketplace.model.User;
import com.marketplace.util.ReceiptPdfGenerator;

// Controller: handles the whole checkout / purchase flow.
// It validates input, does the points maths, saves the transaction,
// updates points, writes reward logs and returns the final Transaction.
// (The SQL for transactions and reward_logs lives here so it is easy to find.)
public class TransactionController {

    // ============ LIVE DEMO CONSTANTS: EDIT THESE TWO LINES ============
    // 1 point = RM0.10 discount (10 points = RM1.00)
    public static final double POINT_VALUE_RM = 0.10;
    // Earn 1 point per RM1.00 spent (subclasses add their own bonus on top)
    public static final int POINTS_PER_RM = 1;
    // =====================================================================

    private ItemController itemController;
    private AuthController authController;

    public TransactionController() {
        this.itemController = new ItemController();
        this.authController = new AuthController();
    }

    // LIVE PREVIEW calculation used by CheckoutFrame while typing.
    // Returns double[] { discountAmount, finalPrice } so the GUI can
    // update its labels instantly without touching the database.
    public double[] previewCheckout(double originalPrice, int pointsRedeemed)
            throws InvalidInputException {

        // Validate: points cannot be negative
        if (pointsRedeemed < 0) {
            throw new InvalidInputException("Points to redeem cannot be negative.");
        }

        // Formula: discount = points x POINT_VALUE_RM (1 point = RM0.10)
        double discountAmount = pointsRedeemed * POINT_VALUE_RM;

        // Rule: discount can never be bigger than the original price
        if (discountAmount > originalPrice) {
            discountAmount = originalPrice;
        }

        // Formula: final price = original price - discount
        double finalPrice = originalPrice - discountAmount;

        double[] result = new double[2];
        result[0] = discountAmount;
        result[1] = finalPrice;
        return result;
    }

    // CONFIRM PURCHASE: the full flow when the buyer clicks "Confirm Purchase".
    // Payment is taken from the buyer's money balance (top up first if needed).
    // Returns the saved Transaction (with txId) so the GUI can export the receipt.
    public Transaction confirmPurchase(User buyer, MarketplaceItem item, int pointsRedeemed)
            throws InsufficientPointsException, InsufficientBalanceException, InvalidInputException {

        // Role rule: only buyers (customers) can purchase.
        // The shop staff (sellers) manage listings, they do not buy.
        if (!buyer.getRole().equals("buyer")) {
            throw new InvalidInputException("Only buyer accounts can purchase items.");
        }

        // Validate: buyer cannot buy their own item
        if (buyer.getUserId() == item.getSellerId()) {
            throw new InvalidInputException("You cannot buy your own item.");
        }

        // Re-check with the FRESH item row: the item may have been sold
        // from another checkout window since this one was opened
        MarketplaceItem freshItem = itemController.getItem(item.getItemId());
        if (freshItem == null || !freshItem.getStatus().equals("available")) {
            throw new InvalidInputException("This item is no longer available.");
        }

        // Validate: points cannot be negative
        if (pointsRedeemed < 0) {
            throw new InvalidInputException("Points to redeem cannot be negative.");
        }

        // Load the FRESH buyer row so the checks use the real values
        // (the buyer may have topped up in another window since login)
        User freshBuyer = authController.findUserById(buyer.getUserId());
        if (freshBuyer != null) {
            buyer.setPointsBalance(freshBuyer.getPointsBalance());
            buyer.setBalance(freshBuyer.getBalance());
        }

        // Validate: cannot redeem more points than the buyer owns (custom exception)
        if (pointsRedeemed > buyer.getPointsBalance()) {
            throw new InsufficientPointsException(
                    "You only have " + buyer.getPointsBalance() + " points but tried to redeem "
                    + pointsRedeemed + " points.");
        }

        double originalPrice = item.getPrice();

        // Formula: discount = points x POINT_VALUE_RM (1 point = RM0.10)
        double discountAmount = pointsRedeemed * POINT_VALUE_RM;

        // Rule: discount can never be bigger than the original price.
        // Only the points actually used for the discount are deducted,
        // so the buyer never spends points beyond the item's value.
        if (discountAmount > originalPrice) {
            discountAmount = originalPrice;
            pointsRedeemed = (int) Math.round(originalPrice / POINT_VALUE_RM);
        }

        // Formula: final price = original price - discount
        double finalPrice = originalPrice - discountAmount;

        // Validate: the buyer's money balance must cover the final price
        // (custom exception, rounded to 2 decimals to avoid float drift)
        double roundedFinalPrice = Math.round(finalPrice * 100.0) / 100.0;
        if (roundedFinalPrice > buyer.getBalance()) {
            throw new InsufficientBalanceException(
                    "Final price is RM" + String.format("%.2f", roundedFinalPrice)
                    + " but your balance is only RM" + String.format("%.2f", buyer.getBalance())
                    + ". Please top up your balance first.");
        }

        // Formula: points earned comes from the ITEM subclass override
        // (ElectronicsItem, ClothingItem, BookItem each calculate differently)
        int pointsEarned = item.calculateRewardPoints();

        // Current date-time as text for the tx_date column
        String now = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                .format(new Timestamp(System.currentTimeMillis()));

        // Build the Transaction model object and save it
        Transaction transaction = new Transaction(0, buyer.getUserId(), item.getItemId(),
                originalPrice, pointsRedeemed, discountAmount, finalPrice, pointsEarned, now, 0);
        int newTxId = insertTransaction(transaction);
        if (newTxId == 0) {
            // INSERT failed: stop here so the item is NOT marked sold
            // and the buyer's points are NOT deducted
            throw new RuntimeException("Could not save the transaction. Is the database running?");
        }
        transaction.setTxId(newTxId);

        // Mark the item as sold so it disappears from the marketplace
        if (!itemController.markAsSold(item.getItemId())) {
            throw new RuntimeException("Could not mark the item as sold.");
        }

        // Update the buyer's points balance: minus redeemed, plus earned
        if (!authController.updateUserPoints(buyer.getUserId(), -pointsRedeemed)
                || !authController.updateUserPoints(buyer.getUserId(), pointsEarned)) {
            throw new RuntimeException("Could not update the points balance.");
        }

        // Deduct the money paid from the buyer's balance (payment)
        if (!authController.updateUserBalance(buyer.getUserId(), -roundedFinalPrice)) {
            throw new RuntimeException("Could not update the balance.");
        }

        // Reward log 1: points redeemed (negative change)
        insertRewardLog(new RewardLog(0, buyer.getUserId(), newTxId,
                -pointsRedeemed, "Points redeemed at checkout", now));

        // Reward log 2: points earned from the purchase (positive change)
        insertRewardLog(new RewardLog(0, buyer.getUserId(), newTxId,
                pointsEarned, "Points earned from purchase", now));

        // Refresh the buyer object so the GUI shows the NEW points AND balance
        User afterBuyer = authController.findUserById(buyer.getUserId());
        if (afterBuyer != null) {
            buyer.setPointsBalance(afterBuyer.getPointsBalance());
            buyer.setBalance(afterBuyer.getBalance());
        }

        return transaction;
    }

    // TOP UP: the buyer adds points to their own balance (RM1 = 1 point).
    // Returns the new balance so the GUI can refresh its labels.
    public int topUpPoints(User buyer, String amountText) throws InvalidInputException {

        // Role rule: only buyers hold a points balance
        if (!buyer.getRole().equals("buyer")) {
            throw new InvalidInputException("Only buyer accounts can top up points.");
        }

        // Validate: the amount must be a positive number
        double amountRm = 0.0;
        try {
            amountRm = Double.parseDouble(amountText.trim());
        } catch (Exception e) {
            throw new InvalidInputException("Top-up amount must be a number, for example 50.00");
        }
        if (amountRm <= 0) {
            throw new InvalidInputException("Top-up amount must be more than RM0.00.");
        }

        // Base rule: RM1 = 1 point (rounded down)
        int pointsToAdd = (int) amountRm;
        if (pointsToAdd <= 0) {
            throw new InvalidInputException("RM1.00 gives 1 point, so the amount is too small.");
        }

        // Update the balance in the database
        if (!authController.updateUserPoints(buyer.getUserId(), pointsToAdd)) {
            throw new RuntimeException("Could not save the top-up. Is the database running?");
        }

        // Write a reward log so the top-up shows in the points history
        // (tx_id is NULL because a top-up is not a purchase)
        String now = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                .format(new Timestamp(System.currentTimeMillis()));
        RewardLog log = new RewardLog(0, buyer.getUserId(), 0,
                pointsToAdd, "Top-up: RM" + String.format("%.2f", amountRm), now);
        insertRewardLogNullTx(log);

        // Refresh the buyer object so the GUI shows the new balance
        User freshBuyer = authController.findUserById(buyer.getUserId());
        if (freshBuyer != null) {
            buyer.setPointsBalance(freshBuyer.getPointsBalance());
        }
        return buyer.getPointsBalance();
    }

    // TOP UP BALANCE: the buyer adds money (RM) to their own balance.
    // Any amount MORE than RM1.00 is accepted (no upper limit).
    // Returns the new balance so the GUI can refresh its labels.
    public double topUpBalance(User buyer, String amountText) throws InvalidInputException {

        // Role rule: only buyers hold a money balance
        if (!buyer.getRole().equals("buyer")) {
            throw new InvalidInputException("Only buyer accounts can top up the balance.");
        }

        // Validate: the amount must be a number
        double amountRm = 0.0;
        try {
            amountRm = Double.parseDouble(amountText.trim());
        } catch (Exception e) {
            throw new InvalidInputException("Top-up amount must be a number, for example 50.00");
        }

        // Rule: the amount must be more than RM1 (no other restriction)
        if (amountRm <= 1.0) {
            throw new InvalidInputException("Top-up amount must be more than RM1.00.");
        }

        // Round to 2 decimals so the balance stays a clean money value
        double roundedAmount = Math.round(amountRm * 100.0) / 100.0;

        // Update the balance in the database
        if (!authController.updateUserBalance(buyer.getUserId(), roundedAmount)) {
            throw new RuntimeException("Could not save the top-up. Is the database running?");
        }

        // Refresh the buyer object so the GUI shows the new balance
        User freshBuyer = authController.findUserById(buyer.getUserId());
        if (freshBuyer != null) {
            buyer.setBalance(freshBuyer.getBalance());
        }
        return buyer.getBalance();
    }

    // View all past transactions of one buyer (newest first, active only)
    public ArrayList<Transaction> getMyTransactions(int buyerId) {
        ArrayList<Transaction> transactionList = new ArrayList<Transaction>();
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        try {
            connection = DatabaseConnection.getConnection();

            // SQL: join with items to get the item title for display
            String sql = "SELECT t.*, i.title AS item_title FROM transactions t "
                    + "JOIN items i ON t.item_id = i.item_id "
                    + "WHERE t.buyer_id = ? AND t.is_deleted = 0 ORDER BY t.tx_id DESC";
            statement = connection.prepareStatement(sql);
            statement.setInt(1, buyerId);
            resultSet = statement.executeQuery();

            while (resultSet.next()) {
                Transaction transaction = new Transaction();
                transaction.setTxId(resultSet.getInt("tx_id"));
                transaction.setBuyerId(resultSet.getInt("buyer_id"));
                transaction.setItemId(resultSet.getInt("item_id"));
                transaction.setOriginalPrice(resultSet.getDouble("original_price"));
                transaction.setPointsRedeemed(resultSet.getInt("points_redeemed"));
                transaction.setDiscountAmount(resultSet.getDouble("discount_amount"));
                transaction.setFinalPrice(resultSet.getDouble("final_price"));
                transaction.setPointsEarned(resultSet.getInt("points_earned"));
                transaction.setTxDate(resultSet.getString("tx_date"));
                transaction.setIsDeleted(resultSet.getInt("is_deleted"));
                transaction.setTxTitle(resultSet.getString("item_title"));
                transactionList.add(transaction);
            }
        } catch (Exception e) {
            System.out.println("TransactionController.getMyTransactions error: " + e.getMessage());
        } finally {
            DatabaseConnection.close(connection, statement, resultSet);
        }
        return transactionList;
    }

    // Export the PDF receipt for a saved transaction
    public String exportReceipt(Transaction transaction, String buyerName) {
        ReceiptPdfGenerator generator = new ReceiptPdfGenerator();
        return generator.generateReceipt(transaction, buyerName);
    }

    // VIEW: reward log history of the logged-in user (1 user -> many logs)
    public ArrayList<RewardLog> getRewardLogs(int userId) {
        ArrayList<RewardLog> logList = new ArrayList<RewardLog>();
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        try {
            connection = DatabaseConnection.getConnection();

            // SQL: every point change for this user, newest first
            String sql = "SELECT * FROM reward_logs WHERE user_id = ? ORDER BY log_id DESC";
            statement = connection.prepareStatement(sql);
            statement.setInt(1, userId);
            resultSet = statement.executeQuery();

            while (resultSet.next()) {
                RewardLog log = new RewardLog();
                log.setLogId(resultSet.getInt("log_id"));
                log.setUserId(resultSet.getInt("user_id"));
                log.setTxId(resultSet.getInt("tx_id"));
                log.setChangeAmount(resultSet.getInt("change_amount"));
                log.setReason(resultSet.getString("reason"));
                log.setCreatedAt(resultSet.getString("created_at"));
                logList.add(log);
            }
        } catch (Exception e) {
            System.out.println("TransactionController.getRewardLogs error: " + e.getMessage());
        } finally {
            DatabaseConnection.close(connection, statement, resultSet);
        }
        return logList;
    }

    // ---------- private SQL helpers ----------

    // INSERT a completed transaction, then return the generated tx_id
    // (needed for the PDF receipt file name).
    private int insertTransaction(Transaction transaction) {
        int newTxId = 0;
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        try {
            connection = DatabaseConnection.getConnection();

            // SQL: insert the transaction with all price/point values
            String sql = "INSERT INTO transactions (buyer_id, item_id, original_price, points_redeemed, "
                    + "discount_amount, final_price, points_earned, tx_date, is_deleted) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 0)";
            statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            statement.setInt(1, transaction.getBuyerId());
            statement.setInt(2, transaction.getItemId());
            statement.setDouble(3, transaction.getOriginalPrice());
            statement.setInt(4, transaction.getPointsRedeemed());
            statement.setDouble(5, transaction.getDiscountAmount());
            statement.setDouble(6, transaction.getFinalPrice());
            statement.setInt(7, transaction.getPointsEarned());
            statement.setString(8, transaction.getTxDate());
            statement.executeUpdate();

            // Read back the auto-increment tx_id MySQL generated
            resultSet = statement.getGeneratedKeys();
            if (resultSet.next()) {
                newTxId = resultSet.getInt(1);
            }
        } catch (Exception e) {
            System.out.println("TransactionController.insertTransaction error: " + e.getMessage());
        } finally {
            DatabaseConnection.close(connection, statement, resultSet);
        }
        return newTxId;
    }

    // INSERT: record one point change (positive = earned, negative = redeemed)
    private boolean insertRewardLog(RewardLog log) {        boolean success = false;
        Connection connection = null;
        PreparedStatement statement = null;
        try {
            connection = DatabaseConnection.getConnection();

            // SQL: insert the reward log row
            String sql = "INSERT INTO reward_logs (user_id, tx_id, change_amount, reason, created_at) "
                    + "VALUES (?, ?, ?, ?, ?)";
            statement = connection.prepareStatement(sql);
            statement.setInt(1, log.getUserId());
            statement.setInt(2, log.getTxId());
            statement.setInt(3, log.getChangeAmount());
            statement.setString(4, log.getReason());
            statement.setString(5, log.getCreatedAt());
            statement.executeUpdate();
            success = true;
        } catch (Exception e) {
            System.out.println("TransactionController.insertRewardLog error: " + e.getMessage());
        } finally {
            DatabaseConnection.close(connection, statement, null);
        }
        return success;
    }

    // INSERT a reward log with tx_id = NULL (used for top-ups, which are
    // not linked to any purchase transaction).
    private boolean insertRewardLogNullTx(RewardLog log) {
        boolean success = false;
        Connection connection = null;
        PreparedStatement statement = null;
        try {
            connection = DatabaseConnection.getConnection();
            String sql = "INSERT INTO reward_logs (user_id, tx_id, change_amount, reason, created_at) "
                    + "VALUES (?, NULL, ?, ?, ?)";
            statement = connection.prepareStatement(sql);
            statement.setInt(1, log.getUserId());
            statement.setInt(2, log.getChangeAmount());
            statement.setString(3, log.getReason());
            statement.setString(4, log.getCreatedAt());
            statement.executeUpdate();
            success = true;
        } catch (Exception e) {
            System.out.println("TransactionController.insertRewardLogNullTx error: " + e.getMessage());
        } finally {
            DatabaseConnection.close(connection, statement, null);
        }
        return success;
    }
}
