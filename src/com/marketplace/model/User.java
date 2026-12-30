package com.marketplace.model;

// Model class: represents one row of the "users" table.
// Implements Rewardable so a User can display its own summary (interface concept).
public class User implements Rewardable {

    private int userId;
    private String name;
    private String email;
    private String password;
    private String role;          // "buyer" or "seller"
    private int pointsBalance;
    private double balance;       // buyer's money balance in RM (wallet)
    private int isDeleted;        // 0 = active, 1 = soft-deleted

    // Default no-arg constructor (constructor overloading)
    public User() {
        this.userId = 0;
        this.name = "";
        this.email = "";
        this.password = "";
        this.role = "buyer";
        this.pointsBalance = 0;
        this.balance = 0.0;
        this.isDeleted = 0;
    }

    // Parameterized constructor
    public User(int userId, String name, String email, String password,
                String role, int pointsBalance, int isDeleted) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
        this.pointsBalance = pointsBalance;
        this.balance = 0.0;
        this.isDeleted = isDeleted;
    }

    // Parameterized constructor with balance (constructor overloading)
    public User(int userId, String name, String email, String password,
                String role, int pointsBalance, double balance, int isDeleted) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
        this.pointsBalance = pointsBalance;
        this.balance = balance;
        this.isDeleted = isDeleted;
    }

    // Getters and setters
    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public int getPointsBalance() {
        return pointsBalance;
    }

    public void setPointsBalance(int pointsBalance) {
        this.pointsBalance = pointsBalance;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public int getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(int isDeleted) {
        this.isDeleted = isDeleted;
    }

    // Implemented from the Rewardable interface.
    // Sellers do not earn/spend points, so the balance only shows for buyers.
    @Override
    public String displaySummary() {
        if (role.equals("seller")) {
            return name + " (" + email + ") | Role: " + role;
        }
        return name + " (" + email + ") | Role: " + role
                + " | Points: " + pointsBalance
                + " | Balance: RM" + String.format("%.2f", balance);
    }
}
