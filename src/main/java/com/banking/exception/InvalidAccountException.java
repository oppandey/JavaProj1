package com.banking.exception;

/**
 * Custom exception for invalid account operations
 */
public class InvalidAccountException extends Exception {
    
    public InvalidAccountException(String message) {
        super(message);
    }
    
    public InvalidAccountException(String message, Throwable cause) {
        super(message, cause);
    }
}
