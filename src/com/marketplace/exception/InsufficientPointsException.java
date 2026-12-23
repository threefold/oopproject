package com.marketplace.exception;

// Custom exception: thrown when the buyer tries to redeem
// more points than they actually have in points_balance.
public class InsufficientPointsException extends Exception {

    // Default constructor (constructor overloading)
    public InsufficientPointsException() {
        super("Not enough points to redeem.");
    }

    // Constructor with a custom message
    public InsufficientPointsException(String message) {
        super(message);
    }
}
