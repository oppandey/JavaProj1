package com.banking.model;

import com.banking.exception.InvalidAccountException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test cases for SavingsAccount class
 */
public class SavingsAccountTest {
    
    private SavingsAccount savingsAccount;
    
    @BeforeEach
    public void setUp() throws InvalidAccountException {
        savingsAccount = new SavingsAccount("1111111111", "Alice Smith", 10000.0, "HDFC0012345");
    }
    
    // ============ Savings Account Creation Tests ============
    
    @Test
    public void testValidSavingsAccountCreation() {
        assertNotNull(savingsAccount);
        assertEquals("1111111111", savingsAccount.getAccountNumber());
        assertEquals("Alice Smith", savingsAccount.getHolderName());
        assertEquals(10000.0, savingsAccount.getBalance());
    }
    
    @Test
    public void testInvalidSavingsAccountMinimumBalance() {
        assertThrows(InvalidAccountException.class, () -> 
            new SavingsAccount("1111111111", "Alice Smith", 4999.0, "HDFC0012345"),
            "Savings account requires minimum balance of 5000.0");
    }
    
    @Test
    public void testValidSavingsAccountMinimumBalance() throws InvalidAccountException {
        SavingsAccount account = new SavingsAccount("2222222222", "Bob Johnson", 5000.0, "ICIC0012345");
        assertEquals(5000.0, account.getBalance());
    }
    
    // ============ Withdrawal Limit Tests ============
    
    @Test
    public void testWithdrawWithinLimit() throws InvalidAccountException {
        savingsAccount.withdraw(1000.0);
        assertEquals(9000.0, savingsAccount.getBalance());
        assertEquals(1, savingsAccount.getWithdrawalsThisMonth());
    }
    
    @Test
    public void testMultipleWithdrawalsWithinLimit() throws InvalidAccountException {
        for (int i = 0; i < 5; i++) {
            savingsAccount.withdraw(500.0);
        }
        assertEquals(7500.0, savingsAccount.getBalance());
        assertEquals(5, savingsAccount.getWithdrawalsThisMonth());
    }
    
    @Test
    public void testWithdrawExceedsMonthlyLimit() throws InvalidAccountException {
        // Perform 5 withdrawals
        for (int i = 0; i < 5; i++) {
            savingsAccount.withdraw(500.0);
        }
        
        // 6th withdrawal should fail
        assertThrows(InvalidAccountException.class, () -> 
            savingsAccount.withdraw(500.0),
            "Maximum 5 withdrawals per month allowed");
    }
    
    @Test
    public void testResetMonthlyWithdrawals() throws InvalidAccountException {
        savingsAccount.withdraw(500.0);
        assertEquals(1, savingsAccount.getWithdrawalsThisMonth());
        
        savingsAccount.resetMonthlyWithdrawals();
        assertEquals(0, savingsAccount.getWithdrawalsThisMonth());
    }
    
    // ============ Minimum Balance Protection Tests ============
    
    @Test
    public void testWithdrawMaintainsMinimumBalance() throws InvalidAccountException {
        // Balance is 10000, minimum is 5000
        // Withdrawal of 5000 should succeed (leaving 5000)
        savingsAccount.withdraw(5000.0);
        assertEquals(5000.0, savingsAccount.getBalance());
    }
    
    @Test
    public void testWithdrawViolatesMinimumBalance() {
        assertThrows(InvalidAccountException.class, () -> 
            savingsAccount.withdraw(5001.0),
            "Withdrawal would breach minimum balance requirement of 5000.0");
    }
    
    @Test
    public void testWithdrawMinimumBalanceZero() {
        assertThrows(InvalidAccountException.class, () -> 
            savingsAccount.withdraw(10000.0),
            "Withdrawal would breach minimum balance requirement of 5000.0");
    }
    
    // ============ Interest Tests ============
    
    @Test
    public void testApplyInterest() throws InvalidAccountException {
        double initialBalance = savingsAccount.getBalance();
        savingsAccount.applyInterest();
        
        // Interest is 4% annually, applied quarterly = 1% per quarter
        double expectedInterest = initialBalance * 0.01;
        double expectedBalance = initialBalance + expectedInterest;
        
        assertEquals(expectedBalance, savingsAccount.getBalance(), 0.01);
        assertEquals(expectedInterest, savingsAccount.getInterestEarned(), 0.01);
    }
    
    @Test
    public void testApplyInterestMultipleTimes() throws InvalidAccountException {
        savingsAccount.applyInterest();
        savingsAccount.applyInterest();
        savingsAccount.applyInterest();
        
        // After 3 applications of quarterly interest
        assertTrue(savingsAccount.getInterestEarned() > 0);
    }
    
    @Test
    public void testApplyInterestToInactiveAccount() throws InvalidAccountException {
        savingsAccount.setActive(false);
        double initialBalance = savingsAccount.getBalance();
        savingsAccount.applyInterest();
        
        // Interest should not be applied to inactive account
        assertEquals(initialBalance, savingsAccount.getBalance());
    }
    
    @Test
    public void testInterestAccumulation() throws InvalidAccountException {
        double initialEarned = savingsAccount.getInterestEarned();
        savingsAccount.applyInterest();
        double firstInterest = savingsAccount.getInterestEarned() - initialEarned;
        
        savingsAccount.applyInterest();
        double totalEarned = savingsAccount.getInterestEarned() - initialEarned;
        
        assertTrue(totalEarned > firstInterest);
    }
    
    // ============ Combined Operations Tests ============
    
    @Test
    public void testDepositAndWithdraw() throws InvalidAccountException {
        savingsAccount.deposit(5000.0);
        assertEquals(15000.0, savingsAccount.getBalance());
        
        savingsAccount.withdraw(3000.0);
        assertEquals(12000.0, savingsAccount.getBalance());
    }
    
    @Test
    public void testMultipleOperations() throws InvalidAccountException {
        // Deposit
        savingsAccount.deposit(2000.0);
        assertEquals(12000.0, savingsAccount.getBalance());
        
        // Withdraw 4 times
        for (int i = 0; i < 4; i++) {
            savingsAccount.withdraw(1000.0);
        }
        assertEquals(8000.0, savingsAccount.getBalance());
        assertEquals(4, savingsAccount.getWithdrawalsThisMonth());
        
        // Apply interest
        savingsAccount.applyInterest();
        assertTrue(savingsAccount.getInterestEarned() > 0);
    }
    
    @Test
    public void testAccountDetails() {
        String details = savingsAccount.getAccountDetails();
        assertNotNull(details);
        assertTrue(details.contains("Savings"));
        assertTrue(details.contains("Withdrawals This Month"));
        assertTrue(details.contains("Interest Earned"));
    }
    
    // ============ Edge Cases Tests ============
    
    @Test
    public void testInvalidWithdrawalAmountExceedsMonthlyLimitThenReset() throws InvalidAccountException {
        // Make 5 withdrawals
        for (int i = 0; i < 5; i++) {
            savingsAccount.withdraw(500.0);
        }
        
        // 6th should fail
        assertThrows(InvalidAccountException.class, () -> 
            savingsAccount.withdraw(500.0));
        
        // After reset, should succeed
        savingsAccount.resetMonthlyWithdrawals();
        savingsAccount.withdraw(500.0);
        assertEquals(1, savingsAccount.getWithdrawalsThisMonth());
    }
    
    @Test
    public void testWithdrawalProtectionsApplyInOrder() throws InvalidAccountException {
        // First protection: amount > 0
        assertThrows(InvalidAccountException.class, () -> 
            savingsAccount.withdraw(-100.0));
        
        // Second protection: account active
        savingsAccount.setActive(false);
        assertThrows(InvalidAccountException.class, () -> 
            savingsAccount.withdraw(100.0));
        
        savingsAccount.setActive(true);
        
        // Third protection: sufficient balance
        assertThrows(InvalidAccountException.class, () -> 
            savingsAccount.withdraw(20000.0));
        
        // Fourth protection: minimum balance
        assertThrows(InvalidAccountException.class, () -> 
            savingsAccount.withdraw(5001.0));
    }
    
    @Test
    public void testStaticFields() {
        assertEquals(5000.0, SavingsAccount.getMinimumBalanceRequired());
        assertEquals(0.04, SavingsAccount.getInterestRate());
    }
}
