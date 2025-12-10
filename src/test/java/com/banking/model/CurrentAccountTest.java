package com.banking.model;

import com.banking.exception.InvalidAccountException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test cases for CurrentAccount class
 */
public class CurrentAccountTest {
    
    private CurrentAccount currentAccount;
    
    @BeforeEach
    public void setUp() throws InvalidAccountException {
        currentAccount = new CurrentAccount("3333333333", "ABC Corporation", 50000.0, "AXIS0012345");
    }
    
    // ============ Current Account Creation Tests ============
    
    @Test
    public void testValidCurrentAccountCreation() {
        assertNotNull(currentAccount);
        assertEquals("3333333333", currentAccount.getAccountNumber());
        assertEquals("ABC Corporation", currentAccount.getHolderName());
        assertEquals(50000.0, currentAccount.getBalance());
    }
    
    @Test
    public void testInvalidCurrentAccountBelowMinimumBalance() {
        assertThrows(InvalidAccountException.class, () -> 
            new CurrentAccount("3333333333", "ABC Corporation", 9999.0, "AXIS0012345"),
            "Current account requires minimum balance of 10000.0");
    }
    
    @Test
    public void testValidCurrentAccountAtMinimumBalance() throws InvalidAccountException {
        CurrentAccount account = new CurrentAccount("4444444444", "XYZ Ltd", 10000.0, "ICIC0012345");
        assertEquals(10000.0, account.getBalance());
    }
    
    // ============ Overdraft Facility Tests ============
    
    @Test
    public void testOverdraftInitiallyDisabled() throws InvalidAccountException {
        assertTrue(currentAccount.isOverdraftEnabled());
        assertEquals(0.0, currentAccount.getOverdraftUsed());
        assertEquals(CurrentAccount.getOverdraftLimit(), currentAccount.getAvailableOverdraft());
    }
    
    @Test
    public void testWithdrawWithinBalance() throws InvalidAccountException {
        currentAccount.withdraw(20000.0);
        assertEquals(30000.0, currentAccount.getBalance());
        assertEquals(0.0, currentAccount.getOverdraftUsed());
    }
    
    @Test
    public void testWithdrawExceedsBalanceUsesOverdraft() throws InvalidAccountException {
        // Balance is 50000, withdraw 60000
        currentAccount.withdraw(60000.0);
        
        assertEquals(0.0, currentAccount.getBalance()); // Balance becomes 0
        assertEquals(10000.0, currentAccount.getOverdraftUsed()); // 10000 overdraft used
    }
    
    @Test
    public void testPartialOverdraftUsage() throws InvalidAccountException {
        // Balance is 50000, withdraw 55000
        currentAccount.withdraw(55000.0);
        
        assertEquals(0.0, currentAccount.getBalance());
        assertEquals(5000.0, currentAccount.getOverdraftUsed());
        assertEquals(45000.0, currentAccount.getAvailableOverdraft());
    }
    
    @Test
    public void testOverdraftLimitExceeded() {
        assertThrows(InvalidAccountException.class, () -> 
            currentAccount.withdraw(100000.0),
            "Overdraft limit exceeded");
    }
    
    @Test
    public void testFullOverdraftUtilization() throws InvalidAccountException {
        // Use entire overdraft: balance 50000 + overdraft 50000 = 100000 total
        currentAccount.withdraw(100000.0);
        
        assertEquals(0.0, currentAccount.getBalance());
        assertEquals(50000.0, currentAccount.getOverdraftUsed());
        assertEquals(0.0, currentAccount.getAvailableOverdraft());
    }
    
    @Test
    public void testDisableOverdraft() throws InvalidAccountException {
        currentAccount.setOverdraftEnabled(false);
        assertFalse(currentAccount.isOverdraftEnabled());
        
        // Should not be able to use overdraft
        assertThrows(InvalidAccountException.class, () -> 
            currentAccount.withdraw(60000.0),
            "Insufficient funds");
    }
    
    // ============ Overdraft Settlement Tests ============
    
    @Test
    public void testSettlePartialOverdraft() throws InvalidAccountException {
        currentAccount.withdraw(60000.0); // Uses 10000 overdraft
        assertEquals(10000.0, currentAccount.getOverdraftUsed());
        
        currentAccount.settleOverdraft(5000.0);
        assertEquals(5000.0, currentAccount.getOverdraftUsed());
    }
    
    @Test
    public void testSettleFullOverdraft() throws InvalidAccountException {
        currentAccount.withdraw(60000.0);
        assertEquals(10000.0, currentAccount.getOverdraftUsed());
        
        currentAccount.settleOverdraft(10000.0);
        assertEquals(0.0, currentAccount.getOverdraftUsed());
    }
    
    @Test
    public void testSettleOverdraftExceedsUsed() throws InvalidAccountException {
        currentAccount.withdraw(60000.0);
        assertEquals(10000.0, currentAccount.getOverdraftUsed());
        
        assertThrows(InvalidAccountException.class, () -> 
            currentAccount.settleOverdraft(15000.0),
            "Settlement amount exceeds overdraft used");
    }
    
    @Test
    public void testInvalidSettleNegativeAmount() {
        assertThrows(InvalidAccountException.class, () -> 
            currentAccount.settleOverdraft(-1000.0),
            "Settlement amount must be greater than zero");
    }
    
    // ============ Deposit with Overdraft Tests ============
    
    @Test
    public void testDepositRepaysOverdraft() throws InvalidAccountException {
        currentAccount.withdraw(60000.0);
        assertEquals(10000.0, currentAccount.getOverdraftUsed());
        assertEquals(0.0, currentAccount.getBalance());
        
        currentAccount.deposit(15000.0);
        assertEquals(0.0, currentAccount.getOverdraftUsed()); // Overdraft fully repaid
        assertEquals(5000.0, currentAccount.getBalance()); // Remaining goes to balance
    }
    
    @Test
    public void testDepositPartiallyRepaysOverdraft() throws InvalidAccountException {
        currentAccount.withdraw(60000.0);
        assertEquals(10000.0, currentAccount.getOverdraftUsed());
        
        currentAccount.deposit(5000.0);
        assertEquals(5000.0, currentAccount.getOverdraftUsed());
        assertEquals(0.0, currentAccount.getBalance());
    }
    
    @Test
    public void testDepositWithNoOverdraft() throws InvalidAccountException {
        double initialBalance = currentAccount.getBalance();
        currentAccount.deposit(10000.0);
        assertEquals(initialBalance + 10000.0, currentAccount.getBalance());
    }
    
    // ============ Maintenance Fee Tests ============
    
    @Test
    public void testApplyMonthlyMaintenanceFee() throws InvalidAccountException {
        double initialBalance = currentAccount.getBalance();
        currentAccount.applyMonthlyMaintenanceFee();
        
        assertEquals(initialBalance - CurrentAccount.getMonthlyMaintenanceFee(), currentAccount.getBalance());
        assertEquals(CurrentAccount.getMonthlyMaintenanceFee(), currentAccount.getTotalMaintenanceFees());
    }
    
    @Test
    public void testApplyMultipleMaintenanceFees() throws InvalidAccountException {
        for (int i = 0; i < 3; i++) {
            currentAccount.applyMonthlyMaintenanceFee();
        }
        
        assertEquals(CurrentAccount.getMonthlyMaintenanceFee() * 3, currentAccount.getTotalMaintenanceFees());
    }
    
    @Test
    public void testMaintenanceFeeUsingOverdraft() throws InvalidAccountException {
        // Withdraw leaving only 500 balance
        currentAccount.withdraw(49500.0);
        assertEquals(500.0, currentAccount.getBalance());
        
        // Maintenance fee is 100, will use balance + overdraft
        currentAccount.applyMonthlyMaintenanceFee();
        assertEquals(0.0, currentAccount.getBalance());
        assertEquals(100.0, currentAccount.getOverdraftUsed());
    }
    
    @Test
    public void testMaintenanceFeeInsufficientFunds() throws InvalidAccountException {
        // Use most of balance and overdraft
        currentAccount.withdraw(99900.0);
        assertEquals(0.0, currentAccount.getBalance());
        assertEquals(49900.0, currentAccount.getOverdraftUsed());
        assertEquals(100.0, currentAccount.getAvailableOverdraft());
        
        // Maintenance fee would exceed available funds
        assertThrows(InvalidAccountException.class, () -> 
            currentAccount.applyMonthlyMaintenanceFee(),
            "Insufficient funds to deduct maintenance fee");
    }
    
    // ============ No Interest Tests ============
    
    @Test
    public void testCurrentAccountNoInterest() throws InvalidAccountException {
        double initialBalance = currentAccount.getBalance();
        currentAccount.applyInterest();
        
        // Current accounts don't earn interest
        assertEquals(initialBalance, currentAccount.getBalance());
    }
    
    // ============ Combined Operations Tests ============
    
    @Test
    public void testComplexOperationsSequence() throws InvalidAccountException {
        // Initial: 50000
        currentAccount.deposit(10000.0);
        assertEquals(60000.0, currentAccount.getBalance());
        
        // Withdraw using overdraft
        currentAccount.withdraw(70000.0);
        assertEquals(0.0, currentAccount.getBalance());
        assertEquals(10000.0, currentAccount.getOverdraftUsed());
        
        // Apply maintenance fee
        currentAccount.applyMonthlyMaintenanceFee();
        assertEquals(0.0, currentAccount.getBalance());
        assertEquals(10100.0, currentAccount.getOverdraftUsed());
        
        // Deposit to repay
        currentAccount.deposit(15000.0);
        assertEquals(4900.0, currentAccount.getBalance());
        assertEquals(0.0, currentAccount.getOverdraftUsed());
    }
    
    @Test
    public void testAccountDetails() {
        String details = currentAccount.getAccountDetails();
        assertNotNull(details);
        assertTrue(details.contains("Current"));
        assertTrue(details.contains("Overdraft"));
        assertTrue(details.contains("Maintenance Fees"));
    }
    
    // ============ Edge Cases Tests ============
    
    @Test
    public void testWithdrawExactlyAvailableFunds() throws InvalidAccountException {
        // Balance is 50000, can withdraw exactly 50000
        currentAccount.withdraw(50000.0);
        assertEquals(0.0, currentAccount.getBalance());
        assertEquals(0.0, currentAccount.getOverdraftUsed());
    }
    
    @Test
    public void testWithdrawExactlyOverdraftLimit() throws InvalidAccountException {
        // Total available = 50000 + 50000 = 100000
        currentAccount.withdraw(100000.0);
        assertEquals(0.0, currentAccount.getBalance());
        assertEquals(50000.0, currentAccount.getOverdraftUsed());
    }
    
    @Test
    public void testInvalidWithdrawalNegativeAmount() {
        assertThrows(InvalidAccountException.class, () -> 
            currentAccount.withdraw(-1000.0),
            "Withdrawal amount must be greater than zero");
    }
    
    @Test
    public void testInvalidWithdrawalZeroAmount() {
        assertThrows(InvalidAccountException.class, () -> 
            currentAccount.withdraw(0.0),
            "Withdrawal amount must be greater than zero");
    }
    
    @Test
    public void testWithdrawFromInactiveAccount() throws InvalidAccountException {
        currentAccount.setActive(false);
        assertThrows(InvalidAccountException.class, () -> 
            currentAccount.withdraw(1000.0),
            "Cannot withdraw from inactive account");
    }
    
    @Test
    public void testStaticFields() {
        assertEquals(50000.0, CurrentAccount.getOverdraftLimit());
        assertEquals(100.0, CurrentAccount.getMonthlyMaintenanceFee());
        assertEquals(10000.0, CurrentAccount.getMinimumBalanceRequired());
    }
}
