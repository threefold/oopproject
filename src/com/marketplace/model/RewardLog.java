package com.marketplace.model;

// Model class: represents one row of the "reward_logs" table.
// One buyer can have many RewardLogs (1-to-many relationship).
public class RewardLog {

    private int logId;
    private int buyerId;       // FK: which buyer's points changed (references users.user_id)
    private int txId;          // 0 when the change did not come from a purchase
    private int changeAmount;  // positive = earned, negative = redeemed
    private String reason;
    private String createdAt;  // stored as "yyyy-MM-dd HH:mm:ss" text from MySQL

    // Default no-arg constructor (constructor overloading)
    public RewardLog() {
        this.logId = 0;
        this.buyerId = 0;
        this.txId = 0;
        this.changeAmount = 0;
        this.reason = "";
        this.createdAt = "";
    }

    // Parameterized constructor
    public RewardLog(int logId, int buyerId, int txId, int changeAmount,
                     String reason, String createdAt) {
        this.logId = logId;
        this.buyerId = buyerId;
        this.txId = txId;
        this.changeAmount = changeAmount;
        this.reason = reason;
        this.createdAt = createdAt;
    }

    // Getters and setters
    public int getLogId() {
        return logId;
    }

    public void setLogId(int logId) {
        this.logId = logId;
    }

    public int getBuyerId() {
        return buyerId;
    }

    public void setBuyerId(int buyerId) {
        this.buyerId = buyerId;
    }

    public int getTxId() {
        return txId;
    }

    public void setTxId(int txId) {
        this.txId = txId;
    }

    public int getChangeAmount() {
        return changeAmount;
    }

    public void setChangeAmount(int changeAmount) {
        this.changeAmount = changeAmount;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}
