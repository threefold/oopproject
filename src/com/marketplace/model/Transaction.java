package com.marketplace.model;

// Model class: represents one row of the "transactions" table.
// Implements Rewardable so a Transaction can display its own summary.
public class Transaction implements Rewardable {

    private int txId;
    private int buyerId;
    private int itemId;
    private double originalPrice;
    private int pointsRedeemed;
    private double discountAmount;
    private double finalPrice;
    private int pointsEarned;
    private String txDate;     // stored as "yyyy-MM-dd HH:mm:ss" text from MySQL
    private int isDeleted;
    private String txTitle;    // item title joined from the items table (for display only)
    private String buyerName;  // buyer name joined from the users table (for display only)

    // Default no-arg constructor (constructor overloading)
    public Transaction() {
        this.txId = 0;
        this.buyerId = 0;
        this.itemId = 0;
        this.originalPrice = 0.0;
        this.pointsRedeemed = 0;
        this.discountAmount = 0.0;
        this.finalPrice = 0.0;
        this.pointsEarned = 0;
        this.txDate = "";
        this.isDeleted = 0;
        this.txTitle = "";
    }

    // Parameterized constructor
    public Transaction(int txId, int buyerId, int itemId, double originalPrice,
                       int pointsRedeemed, double discountAmount, double finalPrice,
                       int pointsEarned, String txDate, int isDeleted) {
        this.txId = txId;
        this.buyerId = buyerId;
        this.itemId = itemId;
        this.originalPrice = originalPrice;
        this.pointsRedeemed = pointsRedeemed;
        this.discountAmount = discountAmount;
        this.finalPrice = finalPrice;
        this.pointsEarned = pointsEarned;
        this.txDate = txDate;
        this.isDeleted = isDeleted;
    }

    // Getters and setters
    public int getTxId() {
        return txId;
    }

    public void setTxId(int txId) {
        this.txId = txId;
    }

    public int getBuyerId() {
        return buyerId;
    }

    public void setBuyerId(int buyerId) {
        this.buyerId = buyerId;
    }

    public int getItemId() {
        return itemId;
    }

    public void setItemId(int itemId) {
        this.itemId = itemId;
    }

    public double getOriginalPrice() {
        return originalPrice;
    }

    public void setOriginalPrice(double originalPrice) {
        this.originalPrice = originalPrice;
    }

    public int getPointsRedeemed() {
        return pointsRedeemed;
    }

    public void setPointsRedeemed(int pointsRedeemed) {
        this.pointsRedeemed = pointsRedeemed;
    }

    public double getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(double discountAmount) {
        this.discountAmount = discountAmount;
    }

    public double getFinalPrice() {
        return finalPrice;
    }

    public void setFinalPrice(double finalPrice) {
        this.finalPrice = finalPrice;
    }

    public int getPointsEarned() {
        return pointsEarned;
    }

    public void setPointsEarned(int pointsEarned) {
        this.pointsEarned = pointsEarned;
    }

    public String getTxDate() {
        return txDate;
    }

    public void setTxDate(String txDate) {
        this.txDate = txDate;
    }

    public int getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(int isDeleted) {
        this.isDeleted = isDeleted;
    }

    public String getTxTitle() {
        return txTitle;
    }

    public void setTxTitle(String txTitle) {
        this.txTitle = txTitle;
    }

    public String getBuyerName() {
        return buyerName;
    }

    public void setBuyerName(String buyerName) {
        this.buyerName = buyerName;
    }

    // Implemented from the Rewardable interface
    @Override
    public String displaySummary() {
        return "Transaction #" + txId + " | Item #" + itemId
                + " | Paid RM" + String.format("%.2f", finalPrice)
                + " | Earned " + pointsEarned + " points";
    }
}
