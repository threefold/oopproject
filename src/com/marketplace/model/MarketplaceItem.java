package com.marketplace.model;

// Abstract parent class for all item types (abstract class concept).
// "abstract" means we can NEVER write: new MarketplaceItem(...)
// We only create ElectronicsItem, ClothingItem or BookItem objects,
// but we CAN hold them inside a MarketplaceItem variable (polymorphism).
public abstract class MarketplaceItem {

    private int itemId;
    private int sellerId;
    private String title;
    private String category;       // "Electronics", "Clothing" or "Books"
    private String itemCondition;  // "New", "Like New", "Used" or "Worn"
    private double price;
    private int rewardPoints;     // seller decides: RM1 = 1 point (default)
    private String status;         // "available" or "sold"
    private int isDeleted;         // 0 = active, 1 = soft-deleted

    // Default no-arg constructor (constructor overloading)
    public MarketplaceItem() {
        this.itemId = 0;
        this.sellerId = 0;
        this.title = "";
        this.category = "";
        this.itemCondition = "";
        this.price = 0.0;
        this.rewardPoints = 0;
        this.status = "available";
        this.isDeleted = 0;
    }

    // Parameterized constructor
    public MarketplaceItem(int itemId, int sellerId, String title, String category,
                           String itemCondition, double price, int rewardPoints,
                           String status, int isDeleted) {
        this.itemId = itemId;
        this.sellerId = sellerId;
        this.title = title;
        this.category = category;
        this.itemCondition = itemCondition;
        this.price = price;
        this.rewardPoints = rewardPoints;
        this.status = status;
        this.isDeleted = isDeleted;
    }

    // Abstract method: every subclass MUST override this
    // (the base rule is RM1 = 1 point; subclasses can still add their own bonus)
    public abstract int calculateRewardPoints();

    // The seller-set reward points for this item (default rule: RM1 = 1 point)
    public int getRewardPoints() {
        return rewardPoints;
    }

    public void setRewardPoints(int rewardPoints) {
        this.rewardPoints = rewardPoints;
    }

    // Overloaded helper (method overloading): same method name, different parameters.
    // Version 1: calculate points from a given price (used by CheckoutFrame live preview)
    public int calculateRewardPoints(double price) {
        // Base rule: 1 point per RM1.00 spent, rounded down
        int points = (int) price;
        return points;
    }

    // Version 2: calculate points from a given price plus a bonus (used to add bonus points)
    public int calculateRewardPoints(double price, int extraBonus) {
        int points = (int) price + extraBonus;
        return points;
    }

    // Getters and setters
    public int getItemId() {
        return itemId;
    }

    public void setItemId(int itemId) {
        this.itemId = itemId;
    }

    public int getSellerId() {
        return sellerId;
    }

    public void setSellerId(int sellerId) {
        this.sellerId = sellerId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getItemCondition() {
        return itemCondition;
    }

    public void setItemCondition(String itemCondition) {
        this.itemCondition = itemCondition;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(int isDeleted) {
        this.isDeleted = isDeleted;
    }

    // Shared toString used by JTable display and combo boxes
    @Override
    public String toString() {
        return title + " - RM" + String.format("%.2f", price) + " (" + itemCondition + ")";
    }
}
