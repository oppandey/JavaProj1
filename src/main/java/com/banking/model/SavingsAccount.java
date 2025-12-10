package com.banking.model;

import com.banking.exception.InvalidAccountException;

/**
 * Savings Account class
 * Features: Interest-bearing account with withdrawal limits
 */
public class SavingsAccount extends Account {
    
    private static final double INTEREST_RATE = 0.04; // 4% annual interest
    private static final double MINIMUM_BALANCE_REQUIRED = 5000.0;
    private static final int MAX_WITHDRAWALS_PER_MONTH = 5;
    
    private int withdrawalsThisMonth;
    private double interestEarned;
    
    /**
     * Constructor for Savings Account
     */
    public SavingsAccount(String accountNumber, String holderName, double balance, String ifscCode) 
            throws InvalidAccountException {
        super(accountNumber, holderName, balance, ifscCode);
        validateSavingsBalance(balance);
        this.withdrawalsThisMonth = 0;
        this.interestEarned = 0.0;
    }
    
    /**
     * Validate minimum balance requirement for Savings Account
     */
    private void validateSavingsBalance(double balance) throws InvalidAccountException {
        if (balance < MINIMUM_BALANCE_REQUIRED) {
            throw new InvalidAccountException("Savings account requires minimum balance of " + MINIMUM_BALANCE_REQUIRED);
        }
    }
    
    /**
     * Withdraw with limit validation
     */
    @Override
    public void withdraw(double amount) throws InvalidAccountException {
        if (withdrawalsThisMonth >= MAX_WITHDRAWALS_PER_MONTH) {
            throw new InvalidAccountException("Maximum " + MAX_WITHDRAWALS_PER_MONTH + " withdrawals per month allowed");
        }
        
        if (amount <= 0) {
            throw new InvalidAccountException("Withdrawal amount must be greater than zero");
        }
        
        if (!isActive()) {
            throw new InvalidAccountException("Cannot withdraw from inactive account");
        }
        
        if (amount > getBalance()) {
            throw new InvalidAccountException("Insufficient balance for withdrawal");
        }
        
        // Check if withdrawal would violate minimum balance
        if (getBalance() - amount < MINIMUM_BALANCE_REQUIRED) {
            throw new InvalidAccountException("Withdrawal would breach minimum balance requirement of " + MINIMUM_BALANCE_REQUIRED);
        }
        
        super.withdraw(amount);
        withdrawalsThisMonth++;
    }
    
    /**
     * Apply quarterly interest
     */
    @Override
    public void applyInterest() {
        if (!isActive()) {
            return;
        }
        
        double quarterlyInterest = getBalance() * (INTEREST_RATE / 4);
        try {
            deposit(quarterlyInterest);
            interestEarned += quarterlyInterest;
        } catch (InvalidAccountException e) {
            System.err.println("Failed to apply interest: " + e.getMessage());
        }
    }
    
    /**
     * Reset monthly withdrawal counter
     */
    public void resetMonthlyWithdrawals() {
        withdrawalsThisMonth = 0;
    }
    
    /**
     * Get Savings Account details
     */
    @Override
    public String getAccountDetails() {
        return super.getAccountDetails() + String.format(
                " | Type: Savings | Withdrawals This Month: %d/%d | Total Interest Earned: %.2f",
                withdrawalsThisMonth, MAX_WITHDRAWALS_PER_MONTH, interestEarned);
    }
    
    // Getters
    public int getWithdrawalsThisMonth() {
        return withdrawalsThisMonth;
    }
    
    public double getInterestEarned() {
        return interestEarned;
    }
    
    public static double getMinimumBalanceRequired() {
        return MINIMUM_BALANCE_REQUIRED;
    }
    
    public static double getInterestRate() {
        return INTEREST_RATE;
    }
}
