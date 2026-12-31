package com.marketplace.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import com.marketplace.controller.TransactionController;
import com.marketplace.controller.AuthController;
import com.marketplace.controller.ItemController;
import com.marketplace.exception.InvalidInputException;
import com.marketplace.model.RewardLog;
import com.marketplace.model.Transaction;
import com.marketplace.model.User;
import com.marketplace.model.MarketplaceItem;
import java.util.ArrayList;
import javax.swing.WindowConstants;

// VIEW: the profile window with two tabs:
// Tab 1 "My Profile" = update info + deactivate account,
// Tab 2 "History" = reward logs + past transactions.
// The MarketplaceFrame passes itself in so that after deactivating
// the account it can close the marketplace and return to the login.
public class ProfileFrame extends JFrame implements ActionListener {

    private User loginUser;
    private MarketplaceFrame ownerFrame;   // closed after deactivation

    private AuthController authController;
    private TransactionController transactionController;
    private ItemController itemController;   // seller only: restore deleted listings

    // ---------- Profile tab ----------
    private JLabel infoLabel;      // shows displaySummary() from the interface
    private JTextField nameField;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JButton saveButton;
    private JButton deactivateButton;
    private JButton topUpBalanceButton; // buyers only: add money to the balance
    private JTextField topUpBalanceField; // how much money (RM) to add

    // ---------- History tab ----------
    private JTable rewardLogTable;
    private DefaultTableModel rewardLogTableModel;
    private JTable transactionTable;
    private DefaultTableModel transactionTableModel;
    private JLabel salesTotalLabel;      // seller only: "Total: X items sold, RM Y earned"
    private JPanel historyContentPanel;  // the panel swapped by role (buyer vs seller)
    private JTable deletedTable;         // seller only: soft-deleted listings
    private DefaultTableModel deletedTableModel;
    private JButton restoreButton;       // seller only: restore the selected deleted listing
    private JButton exportReportButton;  // seller only: export the sales report PDF
    private ArrayList<Transaction> currentSales; // sales list kept for the PDF export

    public ProfileFrame(User user, MarketplaceFrame ownerFrame) {
        this.loginUser = user;
        this.ownerFrame = ownerFrame;
        this.authController = new AuthController();
        this.transactionController = new TransactionController();
        this.itemController = new ItemController();

        setTitle("My Profile - " + user.getName());
        setSize(700, 480);
        // Never EXIT on close here: only the login/marketplace window owns the app
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("My Profile", buildProfilePanel());
        tabbedPane.addTab("History", buildHistoryPanel());
        add(tabbedPane, BorderLayout.CENTER);

        refreshHistoryTables();
    }

    // Builds the "My Profile" tab: summary + edit form + buttons
    private JPanel buildProfilePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        // ---------- top: current info via the Rewardable interface ----------
        // displaySummary() comes from the User class implementing Rewardable
        infoLabel = new JLabel(loginUser.displaySummary(), JLabel.CENTER);
        panel.add(infoLabel, BorderLayout.NORTH);

        // ---------- center: edit form ----------
        JPanel formPanel = new JPanel(new GridLayout(3, 2, 5, 5));
        formPanel.add(new JLabel("Name:"));
        nameField = new JTextField(loginUser.getName());
        formPanel.add(nameField);

        formPanel.add(new JLabel("Email:"));
        emailField = new JTextField(loginUser.getEmail());
        formPanel.add(emailField);

        formPanel.add(new JLabel("New Password:"));
        passwordField = new JPasswordField(loginUser.getPassword());
        formPanel.add(passwordField);
        panel.add(formPanel, BorderLayout.CENTER);

        // ---------- bottom: action buttons ----------
        JPanel buttonPanel = new JPanel(new FlowLayout());
        saveButton = new JButton("Save Changes");
        deactivateButton = new JButton("Deactivate Account (Soft Delete)");
        saveButton.addActionListener(this);
        deactivateButton.addActionListener(this);
        buttonPanel.add(saveButton);
        buttonPanel.add(deactivateButton);

        // Enter in the profile form saves the changes
        nameField.addActionListener(this);
        emailField.addActionListener(this);
        passwordField.addActionListener(this);
        getRootPane().setDefaultButton(saveButton);

        // ---------- top-up row: buyers only (sellers do not use points/balance) ----------
        if (loginUser.getRole().equals("buyer")) {
            JPanel balancePanel = new JPanel(new FlowLayout());
            balancePanel.add(new JLabel("Top up balance (any amount > RM1): RM"));
            topUpBalanceField = new JTextField(8);
            balancePanel.add(topUpBalanceField);
            topUpBalanceButton = new JButton("Top Up Balance");
            topUpBalanceButton.addActionListener(this);
            balancePanel.add(topUpBalanceButton);
            // Enter in the top-up field acts like clicking Top Up Balance
            topUpBalanceField.addActionListener(this);

            // Two south panels stacked: buttons + balance top-up
            JPanel southPanel = new JPanel(new GridLayout(2, 1));
            southPanel.add(buttonPanel);
            southPanel.add(balancePanel);
            panel.add(southPanel, BorderLayout.SOUTH);
        } else {
            panel.add(buttonPanel, BorderLayout.SOUTH);
        }

        return panel;
    }

    // Builds the History tab depending on the role:
    // buyer  = Points History + My Purchases (existing view)
    // seller = My Sales (who bought my items, when, how much was paid)
    private JPanel buildHistoryPanel() {
        JPanel wrapper = new JPanel(new BorderLayout());
        if (loginUser.getRole().equals("seller")) {
            historyContentPanel = buildSalesPanel();
        } else {
            historyContentPanel = buildBuyerHistoryPanel();
        }
        wrapper.add(historyContentPanel, BorderLayout.CENTER);
        return wrapper;
    }

    // SELLER view: My Sales table + total line,
    // plus My Deleted Listings with a Restore button
    private JPanel buildSalesPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));

        // ---------- top: My Sales table ----------
        JPanel salesPanel = new JPanel(new BorderLayout(5, 5));
        salesPanel.add(new JLabel("My Sales:"), BorderLayout.NORTH);

        String[] salesColumns = { "Sale ID", "Item", "Buyer", "Price (RM)", "Paid (RM)", "Date & Time" };
        transactionTableModel = new DefaultTableModel(salesColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        transactionTable = new JTable(transactionTableModel);
        salesPanel.add(new JScrollPane(transactionTable), BorderLayout.CENTER);

        // Export button (centered) + summary line, stacked below the table
        exportReportButton = new JButton("Export Sales Report PDF");
        exportReportButton.addActionListener(this);
        JPanel exportPanel = new JPanel(new FlowLayout());
        exportPanel.add(exportReportButton);

        salesTotalLabel = new JLabel(" ");
        salesTotalLabel.setFont(salesTotalLabel.getFont().deriveFont(java.awt.Font.BOLD));
        JPanel totalPanel = new JPanel(new FlowLayout());
        totalPanel.add(salesTotalLabel);

        JPanel southPanel = new JPanel(new GridLayout(2, 1));
        southPanel.add(exportPanel);
        southPanel.add(totalPanel);
        salesPanel.add(southPanel, BorderLayout.SOUTH);

        // ---------- bottom: My Deleted Listings + Restore button ----------
        JPanel deletedPanel = new JPanel(new BorderLayout(5, 5));
        deletedPanel.add(new JLabel("My Deleted Listings:"), BorderLayout.NORTH);

        String[] deletedColumns = { "Item ID", "Title", "Category", "Price (RM)", "Status" };
        deletedTableModel = new DefaultTableModel(deletedColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        deletedTable = new JTable(deletedTableModel);
        deletedPanel.add(new JScrollPane(deletedTable), BorderLayout.CENTER);

        restoreButton = new JButton("Restore Selected");
        restoreButton.addActionListener(this);
        JPanel restorePanel = new JPanel(new FlowLayout());
        restorePanel.add(restoreButton);
        deletedPanel.add(restorePanel, BorderLayout.SOUTH);

        // Stack the two sections vertically (sales on top, deleted below)
        javax.swing.JSplitPane splitPane = new javax.swing.JSplitPane(
                javax.swing.JSplitPane.VERTICAL_SPLIT, salesPanel, deletedPanel);
        splitPane.setResizeWeight(0.5);
        panel.add(splitPane, BorderLayout.CENTER);

        return panel;
    }

    // BUYER view: reward log table + purchase table (original view, unchanged)
    private JPanel buildBuyerHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        // Reward logs table (1 user -> many reward logs)
        JPanel logPanel = new JPanel(new BorderLayout(5, 5));
        logPanel.add(new JLabel("Points History (reward_logs):"), BorderLayout.NORTH);
        String[] logColumns = { "Log ID", "Tx ID", "Change", "Reason", "Date" };
        rewardLogTableModel = new DefaultTableModel(logColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        rewardLogTable = new JTable(rewardLogTableModel);
        logPanel.add(new JScrollPane(rewardLogTable), BorderLayout.CENTER);
        panel.add(logPanel, BorderLayout.NORTH);

        // Past transactions table
        JPanel txPanel = new JPanel(new BorderLayout(5, 5));
        txPanel.add(new JLabel("My Purchases (transactions):"), BorderLayout.NORTH);
        String[] txColumns = { "Tx ID", "Item", "Original (RM)", "Points Redeemed",
                "Discount (RM)", "Final (RM)", "Points Earned", "Date" };
        transactionTableModel = new DefaultTableModel(txColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        transactionTable = new JTable(transactionTableModel);
        txPanel.add(new JScrollPane(transactionTable), BorderLayout.CENTER);
        panel.add(txPanel, BorderLayout.CENTER);

        return panel;
    }

    // Button + Enter-key actions
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == saveButton || e.getSource() == nameField
                || e.getSource() == emailField || e.getSource() == passwordField) {
            doSaveProfile();
        } else if (e.getSource() == deactivateButton) {
            doDeactivate();
        } else if (e.getSource() == topUpBalanceButton || e.getSource() == topUpBalanceField) {
            doTopUpBalance();
        } else if (e.getSource() == restoreButton) {
            doRestoreSelected();
        } else if (e.getSource() == exportReportButton) {
            doExportSalesReport();
        }
    }

    // TOP UP BALANCE button: add money to the buyer's balance (any amount > RM1)
    private void doTopUpBalance() {
        try {
            double newBalance = transactionController.topUpBalance(loginUser,
                    topUpBalanceField.getText());

            infoLabel.setText(loginUser.displaySummary());
            topUpBalanceField.setText("");

            JOptionPane.showMessageDialog(this,
                    "Top-up successful! Your new balance is RM"
                    + String.format("%.2f", newBalance) + ".",
                    "Top Up Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (InvalidInputException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Invalid Input", JOptionPane.WARNING_MESSAGE);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // SAVE button: update name / email / password in the users table
    private void doSaveProfile() {
        try {
            String name = nameField.getText();
            String email = emailField.getText();
            String password = new String(passwordField.getPassword());

            // Controller validates and does the UPDATE
            User updated = authController.updateProfile(loginUser, name, email, password);

            if (updated != null) {
                loginUser = updated;
                infoLabel.setText(loginUser.displaySummary());
                JOptionPane.showMessageDialog(this, "Profile updated successfully!",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Profile update failed.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (InvalidInputException ex) {
            // Custom exception caught cleanly with a pop-up
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Invalid Input", JOptionPane.WARNING_MESSAGE);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // DEACTIVATE button: soft delete (is_deleted = 1), then back to login
    private void doDeactivate() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Deactivate your account? Your data stays in the database but you cannot login anymore.",
                "Confirm Deactivation", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        // Controller does: UPDATE users SET is_deleted = 1
        boolean success = authController.softDeleteUser(loginUser.getUserId());
        if (success) {
            JOptionPane.showMessageDialog(this,
                    "Account deactivated (is_deleted = 1). Goodbye!",
                    "Deactivated", JOptionPane.INFORMATION_MESSAGE);
            dispose(); // close this profile window
            // Close the marketplace window and go back to the login screen
            if (ownerFrame != null) {
                ownerFrame.dispose();
            }
            new LoginFrame().setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "Deactivation failed.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Fills the history tables with the user's data (role-dependent)
    private void refreshHistoryTables() {
        if (loginUser.getRole().equals("seller")) {
            refreshSalesTable();
            return;
        }

        // ---------- reward logs (buyer only) ----------
        rewardLogTableModel.setRowCount(0);
        ArrayList<RewardLog> logs = transactionController.getRewardLogs(loginUser.getUserId());
        for (int i = 0; i < logs.size(); i++) {
            RewardLog log = logs.get(i);
            Object[] row = { log.getLogId(), log.getTxId(), log.getChangeAmount(),
                    log.getReason(), log.getCreatedAt() };
            rewardLogTableModel.addRow(row);
        }

        // ---------- transactions (buyer only) ----------
        transactionTableModel.setRowCount(0);
        ArrayList<Transaction> transactions =
                transactionController.getMyTransactions(loginUser.getUserId());
        for (int i = 0; i < transactions.size(); i++) {
            Transaction tx = transactions.get(i);
            Object[] row = { tx.getTxId(), tx.getTxTitle(),
                    String.format("%.2f", tx.getOriginalPrice()), tx.getPointsRedeemed(),
                    String.format("%.2f", tx.getDiscountAmount()),
                    String.format("%.2f", tx.getFinalPrice()),
                    tx.getPointsEarned(), tx.getTxDate() };
            transactionTableModel.addRow(row);
        }
    }

    // Fills the seller's My Sales table + the total earned line
    private void refreshSalesTable() {
        transactionTableModel.setRowCount(0);

        ArrayList<Transaction> sales = transactionController.getMySales(loginUser.getUserId());
        currentSales = sales; // kept so the PDF export button can reuse the same data

        int itemCount = 0;
        double totalEarned = 0.0;
        for (int i = 0; i < sales.size(); i++) {
            Transaction sale = sales.get(i);
            Object[] row = { sale.getTxId(), sale.getTxTitle(), sale.getBuyerName(),
                    String.format("%.2f", sale.getOriginalPrice()),
                    String.format("%.2f", sale.getFinalPrice()),
                    sale.getTxDate() };
            transactionTableModel.addRow(row);

            itemCount = itemCount + 1;
            totalEarned = totalEarned + sale.getFinalPrice();
        }

        // Summary line at the bottom (rounded to 2 decimals for clean money display)
        salesTotalLabel.setText("Total: " + itemCount + " items sold, RM"
                + String.format("%.2f", totalEarned) + " earned");

        refreshDeletedTable();
    }

    // EXPORT SALES REPORT button: writes salesreport_<seller_id>.pdf
    // using the same sales data shown in the My Sales table.
    private void doExportSalesReport() {
        // Use the stored sales list; count/total recomputed here for safety
        int itemCount = 0;
        double totalEarned = 0.0;
        for (int i = 0; i < currentSales.size(); i++) {
            itemCount = itemCount + 1;
            totalEarned = totalEarned + currentSales.get(i).getFinalPrice();
        }

        String fileName = transactionController.exportSalesReport(
                loginUser.getUserId(), loginUser.getName(),
                currentSales, itemCount, totalEarned);

        if (fileName != null) {
            JOptionPane.showMessageDialog(this,
                    "Sales report saved as " + fileName + " (in the project folder).",
                    "PDF Exported", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Could not create the PDF file.",
                    "Export Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Fills the seller's "My Deleted Listings" table (soft-deleted items only)
    private void refreshDeletedTable() {
        deletedTableModel.setRowCount(0);

        ArrayList<MarketplaceItem> deletedItems =
                itemController.getDeletedItems(loginUser.getUserId());

        for (int i = 0; i < deletedItems.size(); i++) {
            MarketplaceItem item = deletedItems.get(i);
            Object[] row = { item.getItemId(), item.getTitle(), item.getCategory(),
                    String.format("%.2f", item.getPrice()), item.getStatus() };
            deletedTableModel.addRow(row);
        }
    }

    // RESTORE SELECTED button: flips is_deleted back to 0 for the chosen row.
    // The inverse of the seller's soft delete (same UPDATE, flag back to 0).
    private void doRestoreSelected() {
        int selectedRow = deletedTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a deleted listing first.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int itemId = (int) deletedTableModel.getValueAt(selectedRow, 0);
        String title = (String) deletedTableModel.getValueAt(selectedRow, 1);

        // Confirm before restoring (same pattern as soft delete)
        int confirm = JOptionPane.showConfirmDialog(this,
                "Restore \"" + title + "\"? It will become active again.",
                "Confirm Restore", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        // Controller does: UPDATE items SET is_deleted = 0
        boolean success = itemController.restoreItem(itemId);
        if (success) {
            JOptionPane.showMessageDialog(this,
                    "Listing restored successfully!",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            refreshDeletedTable();

            // Refresh the marketplace window behind this one so the restored
            // item appears immediately (no logout/login needed).
            // It refreshes whichever tab the role has: sellers see My Listings,
            // buyers see the Marketplace (no-op if that tab does not exist).
            if (ownerFrame != null) {
                ownerFrame.refreshMyListingsTable();
                ownerFrame.refreshMarketTable();
            }
        } else {
            JOptionPane.showMessageDialog(this, "Restore failed.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
