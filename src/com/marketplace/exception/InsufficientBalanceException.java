package com.marketplace.exception;

// Custom exception: thrown when the buyer's money balance (RM)
// is not enough to pay the final price of the purchase.
public class InsufficientBalanceException extends Exception {

    // Default constructor (constructor overloading)
    public InsufficientBalanceException() {
        super("Not enough balance to complete the purchase.");
    }

    // Constructor with a custom message
    public InsufficientBalanceException(String message) {
        super(message);
    }
}
