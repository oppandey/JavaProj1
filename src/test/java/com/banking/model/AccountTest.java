package com.banking.model;

import com.banking.exception.InvalidAccountException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test cases for Account class validation
 */
public class AccountTest {
    
    private SavingsAccount savingsAccount;
    
    @BeforeEach
    public void setUp() throws InvalidAccountException {
        savingsAccount = new SavingsAccount("1234567890", "John Doe", 10000.0, "SBIN0012345");
    }
    
    // ============ Account Number Validation Tests ============
    
    @Test
    public void testValidAccountNumberCreation() throws InvalidAccountException {
        assertNotNull(savingsAccount);
        assertEquals("1234567890", savingsAccount.getAccountNumber());
    }
    
    @Test
    public void testInvalidAccountNumberNull() {
        assertThrows(InvalidAccountException.class, () -> 
            new SavingsAccount(null, "John Doe", 10000.0, "SBIN0012345"),
            "Account number cannot be null or empty");
    }
    
    @Test
    public void testInvalidAccountNumberEmpty() {
        assertThrows(InvalidAccountException.class, () -> 
            new SavingsAccount("", "John Doe", 10000.0, "SBIN0012345"),
            "Account number cannot be null or empty");
    }
    
    @ParameterizedTest
    @ValueSource(strings = {"123", "12345678901234567890", "ABCD1234", "123456789!"})
    public void testInvalidAccountNumberFormat(String accountNumber) {
        assertThrows(InvalidAccountException.class, () -> 
            new SavingsAccount(accountNumber, "John Doe", 10000.0, "SBIN0012345"),
            "Account number must be 10-15 digits");
    }
    
    // ============ Holder Name Validation Tests ============
    
    @Test
    public void testValidHolderName() throws InvalidAccountException {
        assertEquals("John Doe", savingsAccount.getHolderName());
    }
    
    @Test
    public void testInvalidHolderNameNull() {
        assertThrows(InvalidAccountException.class, () -> 
            new SavingsAccount("1234567890", null, 10000.0, "SBIN0012345"),
            "Holder name cannot be null or empty");
    }
    
    @Test
    public void testInvalidHolderNameEmpty() {
        assertThrows(InvalidAccountException.class, () -> 
            new SavingsAccount("1234567890", "", 10000.0, "SBIN0012345"),
            "Holder name cannot be null or empty");
    }
    
    @Test
    public void testInvalidHolderNameTooShort() {
        assertThrows(InvalidAccountException.class, () -> 
            new SavingsAccount("1234567890", "JD", 10000.0, "SBIN0012345"),
            "Holder name must be between 3 and 50 characters");
    }
    
    @Test
    public void testInvalidHolderNameTooLong() {
        String longName = "A".repeat(51);
        assertThrows(InvalidAccountException.class, () -> 
            new SavingsAccount("1234567890", longName, 10000.0, "SBIN0012345"),
            "Holder name must be between 3 and 50 characters");
    }
    
    @Test
    public void testInvalidHolderNameWithNumbers() {
        assertThrows(InvalidAccountException.class, () -> 
            new SavingsAccount("1234567890", "John123", 10000.0, "SBIN0012345"),
            "Holder name can only contain letters and spaces");
    }
    
    @Test
    public void testInvalidHolderNameWithSpecialCharacters() {
        assertThrows(InvalidAccountException.class, () -> 
            new SavingsAccount("1234567890", "John@Doe", 10000.0, "SBIN0012345"),
            "Holder name can only contain letters and spaces");
    }
    
    @Test
    public void testUpdateHolderName() throws InvalidAccountException {
        savingsAccount.setHolderName("Jane Doe");
        assertEquals("Jane Doe", savingsAccount.getHolderName());
    }
    
    // ============ Balance Validation Tests ============
    
    @Test
    public void testValidBalance() {
        assertEquals(10000.0, savingsAccount.getBalance());
    }
    
    @Test
    public void testInvalidNegativeBalance() {
        assertThrows(InvalidAccountException.class, () -> 
            new SavingsAccount("1234567890", "John Doe", -5000.0, "SBIN0012345"),
            "Balance cannot be negative");
    }
    
    @Test
    public void testInvalidBalanceBelowMinimum() {
        assertThrows(InvalidAccountException.class, () -> 
            new SavingsAccount("1234567890", "John Doe", 1000.0, "SBIN0012345"),
            "Savings account requires minimum balance of 5000.0");
    }
    
    @Test
    public void testZeroBalance() {
        assertThrows(InvalidAccountException.class, () -> 
            new SavingsAccount("1234567890", "John Doe", 0.0, "SBIN0012345"),
            "Savings account requires minimum balance of 5000.0");
    }
    
    // ============ IFSC Code Validation Tests ============
    
    @Test
    public void testValidIfscCode() {
        assertEquals("SBIN0012345", savingsAccount.getIfscCode());
    }
    
    @Test
    public void testInvalidIfscCodeNull() {
        assertThrows(InvalidAccountException.class, () -> 
            new SavingsAccount("1234567890", "John Doe", 10000.0, null),
            "IFSC code cannot be null or empty");
    }
    
    @Test
    public void testInvalidIfscCodeEmpty() {
        assertThrows(InvalidAccountException.class, () -> 
            new SavingsAccount("1234567890", "John Doe", 10000.0, ""),
            "IFSC code cannot be null or empty");
    }
    
    @ParameterizedTest
    @ValueSource(strings = {"SBIN1234567", "sbin0012345", "SBIN-012345", "SBI0012345", "SBIO012345"})
    public void testInvalidIfscCodeFormat(String ifscCode) {
        assertThrows(InvalidAccountException.class, () -> 
            new SavingsAccount("1234567890", "John Doe", 10000.0, ifscCode),
            "Invalid IFSC code format. Format: ABCD0XXXXXX");
    }
    
    // ============ Deposit Tests ============
    
    @Test
    public void testValidDeposit() throws InvalidAccountException {
        double initialBalance = savingsAccount.getBalance();
        savingsAccount.deposit(5000.0);
        assertEquals(initialBalance + 5000.0, savingsAccount.getBalance());
    }
    
    @Test
    public void testInvalidDepositNegativeAmount() {
        assertThrows(InvalidAccountException.class, () -> 
            savingsAccount.deposit(-1000.0),
            "Deposit amount must be greater than zero");
    }
    
    @Test
    public void testInvalidDepositZeroAmount() {
        assertThrows(InvalidAccountException.class, () -> 
            savingsAccount.deposit(0.0),
            "Deposit amount must be greater than zero");
    }
    
    @Test
    public void testDepositToInactiveAccount() throws InvalidAccountException {
        savingsAccount.setActive(false);
        assertThrows(InvalidAccountException.class, () -> 
            savingsAccount.deposit(1000.0),
            "Cannot deposit to inactive account");
    }
    
    // ============ Withdraw Tests ============
    
    @Test
    public void testValidWithdraw() throws InvalidAccountException {
        double initialBalance = savingsAccount.getBalance();
        savingsAccount.withdraw(2000.0);
        assertEquals(initialBalance - 2000.0, savingsAccount.getBalance());
    }
    
    @Test
    public void testInvalidWithdrawInsufficientBalance() {
        assertThrows(InvalidAccountException.class, () -> 
            savingsAccount.withdraw(15000.0),
            "Insufficient balance for withdrawal");
    }
    
    @Test
    public void testInvalidWithdrawNegativeAmount() {
        assertThrows(InvalidAccountException.class, () -> 
            savingsAccount.withdraw(-1000.0),
            "Withdrawal amount must be greater than zero");
    }
    
    @Test
    public void testInvalidWithdrawZeroAmount() {
        assertThrows(InvalidAccountException.class, () -> 
            savingsAccount.withdraw(0.0),
            "Withdrawal amount must be greater than zero");
    }
    
    @Test
    public void testWithdrawFromInactiveAccount() throws InvalidAccountException {
        savingsAccount.setActive(false);
        assertThrows(InvalidAccountException.class, () -> 
            savingsAccount.withdraw(1000.0),
            "Cannot withdraw from inactive account");
    }
    
    // ============ Account Status Tests ============
    
    @Test
    public void testAccountActiveStatus() {
        assertTrue(savingsAccount.isActive());
    }
    
    @Test
    public void testDeactivateAccount() {
        savingsAccount.setActive(false);
        assertFalse(savingsAccount.isActive());
    }
    
    @Test
    public void testReactivateAccount() {
        savingsAccount.setActive(false);
        assertFalse(savingsAccount.isActive());
        savingsAccount.setActive(true);
        assertTrue(savingsAccount.isActive());
    }
    
    // ============ Account Details Tests ============
    
    @Test
    public void testGetAccountDetails() {
        String details = savingsAccount.getAccountDetails();
        assertNotNull(details);
        assertTrue(details.contains("1234567890"));
        assertTrue(details.contains("John Doe"));
        assertTrue(details.contains("SBIN0012345"));
        assertTrue(details.contains("Savings"));
    }
}
