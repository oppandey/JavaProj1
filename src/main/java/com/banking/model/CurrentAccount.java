package com.banking.model;

import com.banking.exception.InvalidAccountException;

/**
 * Current Account class
 * Features: Business account with overdraft facility, no interest
 */
public class CurrentAccount extends Account {
    
    private static final double OVERDRAFT_LIMIT = 50000.0;
    private static final double MAINTENANCE_FEE = 100.0; // Monthly maintenance fee
    private static final double MINIMUM_BALANCE_REQUIRED = 10000.0;
    
    private double overdraftUsed;
    private boolean overdraftEnabled;
    private double totalMaintenanceFees;
    
    /**
     * Constructor for Current Account
     */
    public CurrentAccount(String accountNumber, String holderName, double balance, String ifscCode) 
            throws InvalidAccountException {
        super(accountNumber, holderName, balance, ifscCode);
        validateCurrentBalance(balance);
        this.overdraftUsed = 0.0;
        this.overdraftEnabled = true;
        this.totalMaintenanceFees = 0.0;
    }
    
    /**
     * Validate minimum balance for Current Account
     */
    private void validateCurrentBalance(double balance) throws InvalidAccountException {
        if (balance < MINIMUM_BALANCE_REQUIRED) {
            throw new InvalidAccountException("Current account requires minimum balance of " + MINIMUM_BALANCE_REQUIRED);
        }
    }
    
    /**
     * Withdraw with overdraft support
     */
    @Override
    public void withdraw(double amount) throws InvalidAccountException {
        if (amount <= 0) {
            throw new InvalidAccountException("Withdrawal amount must be greater than zero");
        }
        
        if (!isActive()) {
            throw new InvalidAccountException("Cannot withdraw from inactive account");
        }
        
        double totalAvailable = getBalance() + (overdraftEnabled ? OVERDRAFT_LIMIT - overdraftUsed : 0);
        
        if (amount > totalAvailable) {
            throw new InvalidAccountException("Insufficient funds. Available: " + totalAvailable);
        }
        
        // First use actual balance
        if (amount <= getBalance()) {
            super.withdraw(amount);
        } else {
            // Use overdraft facility
            double fromBalance = getBalance();
            double fromOverdraft = amount - fromBalance;
            
            if (fromOverdraft > OVERDRAFT_LIMIT - overdraftUsed) {
                throw new InvalidAccountException("Overdraft limit exceeded. Available overdraft: " + 
                        (OVERDRAFT_LIMIT - overdraftUsed));
            }
            
            super.withdraw(fromBalance);
            overdraftUsed += fromOverdraft;
        }
    }
    
    /**
     * Deposit money and reduce overdraft if applicable
     */
    @Override
    public void deposit(double amount) throws InvalidAccountException {
        if (amount <= 0) {
            throw new InvalidAccountException("Deposit amount must be greater than zero");
        }
        
        if (!isActive()) {
            throw new InvalidAccountException("Cannot deposit to inactive account");
        }
        
        // First pay back overdraft
        if (overdraftUsed > 0) {
            double payback = Math.min(amount, overdraftUsed);
            overdraftUsed -= payback;
            amount -= payback;
        }
        
        // Remaining amount goes to balance
        if (amount > 0) {
            super.deposit(amount);
        }
    }
    
    /**
     * Apply monthly maintenance fee
     */
    public void applyMonthlyMaintenanceFee() throws InvalidAccountException {
        if (!isActive()) {
            return;
        }
        
        double totalAvailable = getBalance() + (OVERDRAFT_LIMIT - overdraftUsed);
        
        if (MAINTENANCE_FEE > totalAvailable) {
            throw new InvalidAccountException("Insufficient funds to deduct maintenance fee");
        }
        
        if (MAINTENANCE_FEE <= getBalance()) {
            super.withdraw(MAINTENANCE_FEE);
        } else {
            // Use overdraft for fee
            double fromBalance = getBalance();
            double fromOverdraft = MAINTENANCE_FEE - fromBalance;
            super.withdraw(fromBalance);
            overdraftUsed += fromOverdraft;
        }
        
        totalMaintenanceFees += MAINTENANCE_FEE;
    }
    
    /**
     * No interest for Current Account
     */
    @Override
    public void applyInterest() {
        // Current accounts don't earn interest
    }
    
    /**
     * Settle overdraft by depositing amount
     */
    public void settleOverdraft(double amount) throws InvalidAccountException {
        if (amount <= 0) {
            throw new InvalidAccountException("Settlement amount must be greater than zero");
        }
        
        if (amount > overdraftUsed) {
            throw new InvalidAccountException("Settlement amount exceeds overdraft used");
        }
        
        overdraftUsed -= amount;
    }
    
    /**
     * Get Current Account details
     */
    @Override
    public String getAccountDetails() {
        return super.getAccountDetails() + String.format(
                " | Type: Current | Overdraft Enabled: %s | Overdraft Used: %.2f | Available Overdraft: %.2f | Total Maintenance Fees: %.2f",
                overdraftEnabled, overdraftUsed, OVERDRAFT_LIMIT - overdraftUsed, totalMaintenanceFees);
    }
    
    // Getters and Setters
    public double getOverdraftUsed() {
        return overdraftUsed;
    }
    
    public double getAvailableOverdraft() {
        return OVERDRAFT_LIMIT - overdraftUsed;
    }
    
    public boolean isOverdraftEnabled() {
        return overdraftEnabled;
    }
    
    public void setOverdraftEnabled(boolean enabled) {
        overdraftEnabled = enabled;
    }
    
    public double getTotalMaintenanceFees() {
        return totalMaintenanceFees;
    }
    
    public static double getOverdraftLimit() {
        return OVERDRAFT_LIMIT;
    }
    
    public static double getMonthlyMaintenanceFee() {
        return MAINTENANCE_FEE;
    }
    
    public static double getMinimumBalanceRequired() {
        return MINIMUM_BALANCE_REQUIRED;
    }
}
