package com.banking.model;

import com.banking.exception.InvalidAccountException;

/**
 * Demo class showing usage of Banking Application
 */
public class BankingDemo {
    
    public static void main(String[] args) {
        try {
            System.out.println("=== BANKING APPLICATION DEMO ===\n");
            
            // Create Savings Account
            System.out.println("1. Creating Savings Account...");
            SavingsAccount savingsAccount = new SavingsAccount(
                "1234567890",
                "Alice Johnson",
                15000.0,
                "SBIN0012345"
            );
            System.out.println(savingsAccount.getAccountDetails());
            System.out.println();
            
            // Create Current Account
            System.out.println("2. Creating Current Account...");
            CurrentAccount currentAccount = new CurrentAccount(
                "9876543210",
                "XYZ Corporation",
                100000.0,
                "HDFC0067890"
            );
            System.out.println(currentAccount.getAccountDetails());
            System.out.println();
            
            // Savings Account Operations
            System.out.println("3. Savings Account Operations...");
            System.out.println("   Initial Balance: " + savingsAccount.getBalance());
            
            savingsAccount.deposit(5000.0);
            System.out.println("   After Deposit of 5000: " + savingsAccount.getBalance());
            
            savingsAccount.withdraw(3000.0);
            System.out.println("   After Withdrawal of 3000: " + savingsAccount.getBalance());
            System.out.println("   Withdrawals this month: " + savingsAccount.getWithdrawalsThisMonth());
            
            savingsAccount.applyInterest();
            System.out.println("   After Interest Application: " + savingsAccount.getBalance());
            System.out.println("   Total Interest Earned: " + savingsAccount.getInterestEarned());
            System.out.println();
            
            // Current Account Operations
            System.out.println("4. Current Account Operations...");
            System.out.println("   Initial Balance: " + currentAccount.getBalance());
            System.out.println("   Available Overdraft: " + currentAccount.getAvailableOverdraft());
            
            // Withdraw within balance
            currentAccount.withdraw(50000.0);
            System.out.println("   After Withdrawal of 50000: " + currentAccount.getBalance());
            
            // Withdraw using overdraft
            currentAccount.withdraw(60000.0);
            System.out.println("   After Withdrawal of 60000 (using overdraft): " + currentAccount.getBalance());
            System.out.println("   Overdraft Used: " + currentAccount.getOverdraftUsed());
            System.out.println("   Available Overdraft: " + currentAccount.getAvailableOverdraft());
            
            // Apply maintenance fee
            currentAccount.applyMonthlyMaintenanceFee();
            System.out.println("   After Monthly Maintenance Fee: " + currentAccount.getBalance());
            System.out.println("   Total Maintenance Fees: " + currentAccount.getTotalMaintenanceFees());
            
            // Deposit to repay overdraft
            currentAccount.deposit(70000.0);
            System.out.println("   After Deposit of 70000: " + currentAccount.getBalance());
            System.out.println("   Overdraft Used: " + currentAccount.getOverdraftUsed());
            System.out.println();
            
            // Withdrawal Limit Demo
            System.out.println("5. Savings Account Withdrawal Limit Demo...");
            SavingsAccount savingsAccount2 = new SavingsAccount(
                "1111111111",
                "Bob Smith",
                50000.0,
                "ICIC0012345"
            );
            
            System.out.println("   Making 5 withdrawals (max allowed per month)...");
            for (int i = 1; i <= 5; i++) {
                savingsAccount2.withdraw(1000.0);
                System.out.println("   Withdrawal " + i + " completed. Balance: " + savingsAccount2.getBalance());
            }
            
            System.out.println("   Attempting 6th withdrawal (should fail)...");
            try {
                savingsAccount2.withdraw(1000.0);
            } catch (InvalidAccountException e) {
                System.out.println("   Error: " + e.getMessage());
            }
            
            System.out.println("   Resetting monthly withdrawals...");
            savingsAccount2.resetMonthlyWithdrawals();
            savingsAccount2.withdraw(500.0);
            System.out.println("   After reset, withdrawal successful. Balance: " + savingsAccount2.getBalance());
            System.out.println();
            
            // Validation Demo
            System.out.println("6. Validation Examples (Expected Errors)...");
            
            System.out.println("   a) Invalid Account Number (only 9 digits):");
            try {
                new SavingsAccount("123456789", "Test User", 10000.0, "SBIN0012345");
            } catch (InvalidAccountException e) {
                System.out.println("      Error: " + e.getMessage());
            }
            
            System.out.println("   b) Invalid Holder Name (contains numbers):");
            try {
                new SavingsAccount("1234567890", "John123", 10000.0, "SBIN0012345");
            } catch (InvalidAccountException e) {
                System.out.println("      Error: " + e.getMessage());
            }
            
            System.out.println("   c) Invalid Balance (negative):");
            try {
                new SavingsAccount("1234567890", "John Doe", -5000.0, "SBIN0012345");
            } catch (InvalidAccountException e) {
                System.out.println("      Error: " + e.getMessage());
            }
            
            System.out.println("   d) Invalid IFSC Code (wrong format):");
            try {
                new SavingsAccount("1234567890", "John Doe", 10000.0, "SBIN1234567");
            } catch (InvalidAccountException e) {
                System.out.println("      Error: " + e.getMessage());
            }
            
            System.out.println("   e) Savings Account Minimum Balance Violation:");
            try {
                new SavingsAccount("1234567890", "John Doe", 3000.0, "SBIN0012345");
            } catch (InvalidAccountException e) {
                System.out.println("      Error: " + e.getMessage());
            }
            
            System.out.println("   f) Withdrawal exceeds balance:");
            try {
                savingsAccount.withdraw(50000.0);
            } catch (InvalidAccountException e) {
                System.out.println("      Error: " + e.getMessage());
            }
            
            System.out.println();
            System.out.println("=== DEMO COMPLETED SUCCESSFULLY ===");
            
        } catch (InvalidAccountException e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
