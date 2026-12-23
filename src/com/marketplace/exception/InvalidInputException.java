package com.marketplace.exception;

// Custom exception: thrown when text input is empty or a number is invalid
// (e.g. negative price, non-numeric price, empty email).
public class InvalidInputException extends Exception {

    // Default constructor (constructor overloading)
    public InvalidInputException() {
        super("Invalid input. Please check your values.");
    }

    // Constructor with a custom message
    public InvalidInputException(String message) {
        super(message);
    }
}
