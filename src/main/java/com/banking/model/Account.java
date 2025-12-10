package com.banking.model;

import com.banking.exception.InvalidAccountException;
import java.time.LocalDateTime;
import java.util.regex.Pattern;

/**
 * Abstract base class for all bank accounts
 */
public abstract class Account {
    
    private static final String ACCOUNT_NUMBER_PATTERN = "^[0-9]{10,15}$";
    private static final String IFSC_CODE_PATTERN = "^[A-Z]{4}0[A-Z0-9]{6}$";
    private static final double MINIMUM_BALANCE = 0.0;
    
    private String accountNumber;
    private String holderName;
    private double balance;
    private String ifscCode;
    private LocalDateTime createdDate;
    private boolean isActive;
    
    /**
     * Constructor with validation
     */
    public Account(String accountNumber, String holderName, double balance, String ifscCode) 
            throws InvalidAccountException {
        validateAccountNumber(accountNumber);
        validateHolderName(holderName);
        validateBalance(balance);
        validateIfscCode(ifscCode);
        
        this.accountNumber = accountNumber;
        this.holderName = holderName;
        this.balance = balance;
        this.ifscCode = ifscCode;
        this.createdDate = LocalDateTime.now();
        this.isActive = true;
    }
    
    /**
     * Validate account number format
     */
    protected void validateAccountNumber(String accountNumber) throws InvalidAccountException {
        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            throw new InvalidAccountException("Account number cannot be null or empty");
        }
        if (!Pattern.matches(ACCOUNT_NUMBER_PATTERN, accountNumber)) {
            throw new InvalidAccountException("Account number must be 10-15 digits");
        }
    }
    
    /**
     * Validate holder name
     */
    protected void validateHolderName(String holderName) throws InvalidAccountException {
        if (holderName == null || holderName.trim().isEmpty()) {
            throw new InvalidAccountException("Holder name cannot be null or empty");
        }
        if (holderName.length() < 3 || holderName.length() > 50) {
            throw new InvalidAccountException("Holder name must be between 3 and 50 characters");
        }
        if (!holderName.matches("^[a-zA-Z\\s]*$")) {
            throw new InvalidAccountException("Holder name can only contain letters and spaces");
        }
    }
    
    /**
     * Validate balance
     */
    protected void validateBalance(double balance) throws InvalidAccountException {
        if (balance < MINIMUM_BALANCE) {
            throw new InvalidAccountException("Balance cannot be negative");
        }
    }
    
    /**
     * Validate IFSC code
     */
    protected void validateIfscCode(String ifscCode) throws InvalidAccountException {
        if (ifscCode == null || ifscCode.trim().isEmpty()) {
            throw new InvalidAccountException("IFSC code cannot be null or empty");
        }
        if (!Pattern.matches(IFSC_CODE_PATTERN, ifscCode)) {
            throw new InvalidAccountException("Invalid IFSC code format. Format: ABCD0XXXXXX");
        }
    }
    
    /**
     * Deposit money to account
     */
    public void deposit(double amount) throws InvalidAccountException {
        if (amount <= 0) {
            throw new InvalidAccountException("Deposit amount must be greater than zero");
        }
        if (!isActive) {
            throw new InvalidAccountException("Cannot deposit to inactive account");
        }
        this.balance += amount;
    }
    
    /**
     * Withdraw money from account (can be overridden by subclasses)
     */
    public void withdraw(double amount) throws InvalidAccountException {
        if (amount <= 0) {
            throw new InvalidAccountException("Withdrawal amount must be greater than zero");
        }
        if (!isActive) {
            throw new InvalidAccountException("Cannot withdraw from inactive account");
        }
        if (amount > this.balance) {
            throw new InvalidAccountException("Insufficient balance for withdrawal");
        }
        this.balance -= amount;
    }
    
    /**
     * Abstract method for interest calculation
     */
    public abstract void applyInterest();
    
    /**
     * Get account details
     */
    public String getAccountDetails() {
        return String.format("Account Number: %s | Holder: %s | Balance: %.2f | IFSC: %s | Status: %s",
                accountNumber, holderName, balance, ifscCode, isActive ? "Active" : "Inactive");
    }
    
    // Getters and Setters
    public String getAccountNumber() {
        return accountNumber;
    }
    
    public String getHolderName() {
        return holderName;
    }
    
    public void setHolderName(String holderName) throws InvalidAccountException {
        validateHolderName(holderName);
        this.holderName = holderName;
    }
    
    public double getBalance() {
        return balance;
    }
    
    public String getIfscCode() {
        return ifscCode;
    }
    
    public LocalDateTime getCreatedDate() {
        return createdDate;
    }
    
    public boolean isActive() {
        return isActive;
    }
    
    public void setActive(boolean active) {
        isActive = active;
    }
}
