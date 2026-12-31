package com.marketplace.controller;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

import com.marketplace.database.DatabaseConnection;
import com.marketplace.exception.InvalidInputException;
import com.marketplace.model.BookItem;
import com.marketplace.model.ClothingItem;
import com.marketplace.model.ElectronicsItem;
import com.marketplace.model.MarketplaceItem;

// Controller: handles add / update / soft-delete / search of items.
// (The SQL for the items table lives here so it is easy to find.)
// All items are passed around as the PARENT type MarketplaceItem
// (polymorphism), even when the real object is a subclass.
public class ItemController {

    // Categories shown in the GUI combo boxes.
    // TO ADD A NEW CATEGORY: add its name here, create a subclass of
    // MarketplaceItem, and add one more "else if" in createItem() and
    // in readItem() below.
    public static final String[] CATEGORIES = { "Electronics", "Clothing", "Books" };

    // Conditions shown in the GUI combo boxes
    public static final String[] CONDITIONS = { "New", "Like New", "Used", "Worn" };

    public ItemController() {
    }

    // SEARCH: filter by keyword + category, active items only (is_deleted = 0).
    // Empty keyword and "All Categories" return every active item.
    public ArrayList<MarketplaceItem> searchItems(String keyword, String category) {
        ArrayList<MarketplaceItem> itemList = new ArrayList<MarketplaceItem>();
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        try {
            connection = DatabaseConnection.getConnection();

            // SQL: LIKE '%keyword%' for the search box; is_deleted = 0 hides
            // soft-deleted rows; available items only.
            String sql = "SELECT * FROM items WHERE is_deleted = 0 AND status = 'available' "
                    + "AND title LIKE ? AND (category = ? OR ? = 'All Categories') "
                    + "ORDER BY item_id DESC";
            statement = connection.prepareStatement(sql);
            statement.setString(1, "%" + keyword + "%");
            statement.setString(2, category);
            statement.setString(3, category);
            resultSet = statement.executeQuery();

            // Loop through the rows and build objects (polymorphism happens here)
            while (resultSet.next()) {
                itemList.add(readItem(resultSet));
            }
        } catch (Exception e) {
            System.out.println("ItemController.searchItems error: " + e.getMessage());
        } finally {
            DatabaseConnection.close(connection, statement, resultSet);
        }
        return itemList;
    }

    // Load every item belonging to one seller (used by the My Listings tab)
    public ArrayList<MarketplaceItem> getMyItems(int sellerId) {
        ArrayList<MarketplaceItem> itemList = new ArrayList<MarketplaceItem>();
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        try {
            connection = DatabaseConnection.getConnection();
            String sql = "SELECT * FROM items WHERE seller_id = ? AND is_deleted = 0 ORDER BY item_id DESC";
            statement = connection.prepareStatement(sql);
            statement.setInt(1, sellerId);
            resultSet = statement.executeQuery();
            while (resultSet.next()) {
                itemList.add(readItem(resultSet));
            }
        } catch (Exception e) {
            System.out.println("ItemController.getMyItems error: " + e.getMessage());
        } finally {
            DatabaseConnection.close(connection, statement, resultSet);
        }
        return itemList;
    }

    // Load the soft-deleted items of one seller (used by the
    // "My Deleted Listings" table in the seller's History tab).
    // Same as getMyItems but with the is_deleted filter flipped.
    public ArrayList<MarketplaceItem> getDeletedItems(int sellerId) {
        ArrayList<MarketplaceItem> itemList = new ArrayList<MarketplaceItem>();
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        try {
            connection = DatabaseConnection.getConnection();
            String sql = "SELECT * FROM items WHERE seller_id = ? AND is_deleted = 1 ORDER BY item_id DESC";
            statement = connection.prepareStatement(sql);
            statement.setInt(1, sellerId);
            resultSet = statement.executeQuery();
            while (resultSet.next()) {
                itemList.add(readItem(resultSet));
            }
        } catch (Exception e) {
            System.out.println("ItemController.getDeletedItems error: " + e.getMessage());
        } finally {
            DatabaseConnection.close(connection, statement, resultSet);
        }
        return itemList;
    }

    // RESTORE a soft-deleted listing: flips is_deleted back to 0.
    // This is the inverse of softDeleteItem (same UPDATE, flag set back to 0).
    // The status column is NOT changed: an available item returns to the
    // marketplace, a sold item stays sold (still hidden from buyers).
    public boolean restoreItem(int itemId) {
        boolean success = false;
        Connection connection = null;
        PreparedStatement statement = null;
        try {
            connection = DatabaseConnection.getConnection();
            String sql = "UPDATE items SET is_deleted = 0 WHERE item_id = ?";
            statement = connection.prepareStatement(sql);
            statement.setInt(1, itemId);
            statement.executeUpdate();
            success = true;
        } catch (Exception e) {
            System.out.println("ItemController.restoreItem error: " + e.getMessage());
        } finally {
            DatabaseConnection.close(connection, statement, null);
        }
        return success;
    }

    // Load one item by id (used when the CheckoutFrame opens)
    public MarketplaceItem getItem(int itemId) {
        MarketplaceItem item = null;
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        try {
            connection = DatabaseConnection.getConnection();
            String sql = "SELECT * FROM items WHERE item_id = ? AND is_deleted = 0";
            statement = connection.prepareStatement(sql);
            statement.setInt(1, itemId);
            resultSet = statement.executeQuery();
            if (resultSet.next()) {
                item = readItem(resultSet);
            }
        } catch (Exception e) {
            System.out.println("ItemController.getItem error: " + e.getMessage());
        } finally {
            DatabaseConnection.close(connection, statement, resultSet);
        }
        return item;
    }

    // CREATE a new item: validates input, builds the correct subclass,
    // and inserts it into the database.
    // rewardPointsText: the seller decides how many points the item gives
    // (base rule RM1 = 1 point; an empty box uses that default).
    public boolean addItem(int sellerId, String title, String category,
                           String condition, String priceText, String rewardPointsText)
            throws InvalidInputException {

        // Validate: all fields must be filled
        if (title == null || title.trim().equals("")) {
            throw new InvalidInputException("Please fill in the item title.");
        }
        if (category == null || category.trim().equals("")) {
            throw new InvalidInputException("Please choose a category.");
        }
        if (condition == null || condition.trim().equals("")) {
            throw new InvalidInputException("Please choose a condition.");
        }

        // Validate: price must be a positive number
        double price = parsePrice(priceText);
        if (price <= 0) {
            throw new InvalidInputException("Price must be more than RM0.00.");
        }

        // Seller-set reward points; default rule: RM1 = 1 point
        int rewardPoints = parseRewardPoints(rewardPointsText, price);

        // Build the subclass object based on the chosen category
        MarketplaceItem item = createItem(0, sellerId, title.trim(), category, condition, price,
                rewardPoints, "available", 0);

        Connection connection = null;
        PreparedStatement statement = null;
        try {
            connection = DatabaseConnection.getConnection();

            // SQL: insert new item, status starts as 'available'
            String sql = "INSERT INTO items (seller_id, title, category, item_condition, price, "
                    + "reward_points, status, is_deleted) "
                    + "VALUES (?, ?, ?, ?, ?, ?, 'available', 0)";
            statement = connection.prepareStatement(sql);
            statement.setInt(1, item.getSellerId());
            statement.setString(2, item.getTitle());
            statement.setString(3, item.getCategory());
            statement.setString(4, item.getItemCondition());
            statement.setDouble(5, item.getPrice());
            statement.setInt(6, item.getRewardPoints());
            statement.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException("Database error: " + e.getMessage());
        } finally {
            DatabaseConnection.close(connection, statement, null);
        }
        return true;
    }

    // UPDATE an existing item: validates input and updates the row.
    public boolean updateItem(int itemId, String title, String category,
                              String condition, String priceText, String rewardPointsText)
            throws InvalidInputException {

        // Validate: all fields must be filled
        if (title == null || title.trim().equals("")) {
            throw new InvalidInputException("Please fill in the item title.");
        }
        if (category == null || category.trim().equals("")) {
            throw new InvalidInputException("Please choose a category.");
        }
        if (condition == null || condition.trim().equals("")) {
            throw new InvalidInputException("Please choose a condition.");
        }

        // Validate: price must be a positive number
        double price = parsePrice(priceText);
        if (price <= 0) {
            throw new InvalidInputException("Price must be more than RM0.00.");
        }

        // Seller-set reward points; default rule: RM1 = 1 point
        int rewardPoints = parseRewardPoints(rewardPointsText, price);

        // Build the updated item object
        MarketplaceItem item = createItem(itemId, 0, title.trim(), category, condition, price,
                rewardPoints, "available", 0);

        Connection connection = null;
        PreparedStatement statement = null;
        try {
            connection = DatabaseConnection.getConnection();

            // SQL: update item fields by item_id
            String sql = "UPDATE items SET title = ?, category = ?, item_condition = ?, price = ?, "
                    + "reward_points = ? WHERE item_id = ? AND is_deleted = 0";
            statement = connection.prepareStatement(sql);
            statement.setString(1, item.getTitle());
            statement.setString(2, item.getCategory());
            statement.setString(3, item.getItemCondition());
            statement.setDouble(4, item.getPrice());
            statement.setInt(5, item.getRewardPoints());
            statement.setInt(6, item.getItemId());
            statement.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException("Database error: " + e.getMessage());
        } finally {
            DatabaseConnection.close(connection, statement, null);
        }
        return true;
    }

    // SOFT DELETE: hides the item (is_deleted = 1), the row stays in the DB.
    public boolean softDeleteItem(int itemId) {
        boolean success = false;
        Connection connection = null;
        PreparedStatement statement = null;
        try {
            connection = DatabaseConnection.getConnection();

            // SQL: soft delete flag = 1 (row stays in the database)
            String sql = "UPDATE items SET is_deleted = 1 WHERE item_id = ?";
            statement = connection.prepareStatement(sql);
            statement.setInt(1, itemId);
            statement.executeUpdate();
            success = true;
        } catch (Exception e) {
            System.out.println("ItemController.softDeleteItem error: " + e.getMessage());
        } finally {
            DatabaseConnection.close(connection, statement, null);
        }
        return success;
    }

    // MARK AS SOLD after a successful purchase
    public boolean markAsSold(int itemId) {
        boolean success = false;
        Connection connection = null;
        PreparedStatement statement = null;
        try {
            connection = DatabaseConnection.getConnection();
            String sql = "UPDATE items SET status = 'sold' WHERE item_id = ?";
            statement = connection.prepareStatement(sql);
            statement.setInt(1, itemId);
            statement.executeUpdate();
            success = true;
        } catch (Exception e) {
            System.out.println("ItemController.markAsSold error: " + e.getMessage());
        } finally {
            DatabaseConnection.close(connection, statement, null);
        }
        return success;
    }

    // Helper: turns one ResultSet row into the correct subclass object.
    // This is where polymorphism is created: the return type is the PARENT
    // MarketplaceItem, but the real object depends on the category column.
    private MarketplaceItem readItem(ResultSet resultSet) throws Exception {
        int itemId = resultSet.getInt("item_id");
        int sellerId = resultSet.getInt("seller_id");
        String title = resultSet.getString("title");
        String category = resultSet.getString("category");
        String condition = resultSet.getString("item_condition");
        double price = resultSet.getDouble("price");
        int rewardPoints = resultSet.getInt("reward_points");
        String status = resultSet.getString("status");
        int isDeleted = resultSet.getInt("is_deleted");

        // Decide which subclass to create based on the category
        MarketplaceItem item;
        if (category.equals("Electronics")) {
            item = new ElectronicsItem(itemId, sellerId, title, category, condition, price,
                    rewardPoints, status, isDeleted);
        } else if (category.equals("Clothing")) {
            item = new ClothingItem(itemId, sellerId, title, category, condition, price,
                    rewardPoints, status, isDeleted);
        } else {
            item = new BookItem(itemId, sellerId, title, category, condition, price,
                    rewardPoints, status, isDeleted);
        }
        return item;
    }

    // Helper: creates the correct subclass object for the category.
    // This is the second place polymorphism is created.
    private MarketplaceItem createItem(int itemId, int sellerId, String title, String category,
                                       String condition, double price, int rewardPoints,
                                       String status, int isDeleted) {
        MarketplaceItem item;
        if (category.equals("Electronics")) {
            item = new ElectronicsItem(itemId, sellerId, title, category, condition, price,
                    rewardPoints, status, isDeleted);
        } else if (category.equals("Clothing")) {
            item = new ClothingItem(itemId, sellerId, title, category, condition, price,
                    rewardPoints, status, isDeleted);
        } else {
            item = new BookItem(itemId, sellerId, title, category, condition, price,
                    rewardPoints, status, isDeleted);
        }
        return item;
    }

    // Helper: safely converts the price text box into a double.
    // Throws InvalidInputException when the text is not a valid number.
    private double parsePrice(String priceText) throws InvalidInputException {
        double price = 0.0;
        try {
            price = Double.parseDouble(priceText.trim());
        } catch (Exception e) {
            throw new InvalidInputException("Price must be a number, for example 45.50");
        }
        return price;
    }

    // Helper: turns the reward points text box into an int.
    // Empty box = default rule: RM1 = 1 point (rounded down).
    private int parseRewardPoints(String rewardPointsText, double price)
            throws InvalidInputException {
        if (rewardPointsText == null || rewardPointsText.trim().equals("")) {
            return (int) price; // RM1 = 1 point default
        }
        int rewardPoints = 0;
        try {
            rewardPoints = Integer.parseInt(rewardPointsText.trim());
        } catch (Exception e) {
            throw new InvalidInputException("Reward points must be a whole number, for example 45.");
        }
        if (rewardPoints < 0) {
            throw new InvalidInputException("Reward points cannot be negative.");
        }
        return rewardPoints;
    }
}
