# Banking Application

A comprehensive Java Banking Application for managing different types of bank accounts with validation, interest calculation, and transaction management.
A comprehensive Java Banking Application for managing different types of bank accounts with validation, interest calculation, and transaction management.
A comprehensive Java Banking Application for managing different types of bank accounts with validation, interest calculation, and transaction management.
A comprehensive Java Banking Application for managing different types of bank accounts with validation, interest calculation, and transaction management.

## Project Structure

```
JavaProj1/
├── src/
│   ├── main/java/com/banking/
│   │   ├── model/
│   │   │   ├── Account.java              (Abstract base class)
│   │   │   ├── SavingsAccount.java       (Savings account implementation)
│   │   │   └── CurrentAccount.java       (Current account implementation)
│   │   └── exception/
│   │       └── InvalidAccountException.java (Custom exception)
│   └── test/java/com/banking/
│       └── model/
│           ├── AccountTest.java          (Account validation tests)
│           ├── SavingsAccountTest.java   (Savings account tests)
│           └── CurrentAccountTest.java   (Current account tests)
├── pom.xml                                (Maven configuration)
└── README.md                              (This file)
```

## Features

### 1. Account (Abstract Base Class)

**Data Members:**
- `accountNumber` - Unique 10-15 digit account number
- `holderName` - Account holder's name (3-50 characters, letters only)
- `balance` - Current account balance (non-negative)
- `ifscCode` - IFSC code for the bank branch (ABCD0XXXXXX format)
- `createdDate` - Account creation timestamp
- `isActive` - Account status (active/inactive)

**Validations:**
- Account number must be 10-15 digits
- Holder name must be 3-50 characters with only letters and spaces
- Balance cannot be negative
- IFSC code must follow Indian banking standards (ABCD0XXXXXX)

**Methods:**
- `deposit(double amount)` - Add money to account
- `withdraw(double amount)` - Withdraw money from account
- `applyInterest()` - Abstract method for interest calculation
- `getAccountDetails()` - Get account information summary

### 2. SavingsAccount (Extends Account)

**Additional Features:**
- **Interest Rate:** 4% annually (1% quarterly)
- **Minimum Balance:** ₹5,000
- **Withdrawal Limit:** Maximum 5 withdrawals per month
- **Overdraft:** Not allowed

**Key Validations:**
- Enforces minimum balance of ₹5,000
- Tracks monthly withdrawals
- Prevents withdrawal if it breaches minimum balance
- Prevents exceeding 5 withdrawals per month

**Methods:**
- `resetMonthlyWithdrawals()` - Reset monthly withdrawal counter
- `applyInterest()` - Apply quarterly interest (4% annually)
- `getInterestEarned()` - Get total interest earned

**Example Usage:**
```java
SavingsAccount savings = new SavingsAccount("1234567890", "John Doe", 10000.0, "SBIN0012345");
savings.deposit(5000.0);           // Balance: 15000
savings.withdraw(2000.0);           // Balance: 13000
savings.applyInterest();            // Quarterly interest applied
```

### 3. CurrentAccount (Extends Account)

**Additional Features:**
- **Overdraft Facility:** Up to ₹50,000
- **Minimum Balance:** ₹10,000
- **Monthly Maintenance Fee:** ₹100
- **No Interest:** Current accounts don't earn interest
- **Unlimited Transactions:** No withdrawal limits

**Key Validations:**
- Enforces minimum balance of ₹10,000
- Tracks overdraft usage
- Maintains maintenance fee records
- Deposits automatically repay overdraft before adding to balance

**Methods:**
- `settleOverdraft(double amount)` - Repay overdraft
- `applyMonthlyMaintenanceFee()` - Deduct maintenance fee
- `getOverdraftUsed()` - Get current overdraft usage
- `getAvailableOverdraft()` - Get available overdraft limit

**Example Usage:**
```java
CurrentAccount current = new CurrentAccount("2345678901", "ABC Corporation", 50000.0, "HDFC0012345");
current.deposit(20000.0);          // Balance: 70000
current.withdraw(60000.0);         // Balance: 0, Overdraft used: 10000
current.applyMonthlyMaintenanceFee(); // Fee applied
current.deposit(15000.0);          // Repays overdraft first, then adds to balance
```

## Test Cases

### AccountTest.java (52 test cases)
- Account number validation (null, empty, invalid format, length)
- Holder name validation (null, empty, length, special characters)
- Balance validation (negative, below minimum)
- IFSC code validation (null, empty, invalid format)
- Deposit operations and validations
- Withdrawal operations and validations
- Account status management

### SavingsAccountTest.java (30 test cases)
- Savings account creation and validation
- Withdrawal limit enforcement (maximum 5 per month)
- Minimum balance protection
- Interest calculation and accumulation
- Monthly withdrawal counter reset
- Combined operations (deposit, withdraw, interest)
- Edge cases and order of validation checks

### CurrentAccountTest.java (35 test cases)
- Current account creation and validation
- Overdraft facility usage and limits
- Partial and full overdraft utilization
- Overdraft settlement and repayment
- Deposit with overdraft repayment
- Monthly maintenance fee application
- Complex operation sequences
- Edge cases with overdraft limits

**Total Test Cases: 117**

## Building the Project

### Using Maven

```bash
# Navigate to project directory
cd d:\Delivery\GHCP\JavaProj1

# Clean and compile
mvn clean compile

# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=SavingsAccountTest

# Run specific test method
mvn test -Dtest=AccountTest#testValidAccountNumberCreation

# Build JAR
mvn package
```

### Using Java Compiler

```bash
# Compile
javac -d bin src/main/java/com/banking/exception/*.java
javac -d bin -cp bin src/main/java/com/banking/model/*.java

# Run tests (requires JUnit in classpath)
javac -d bin -cp bin:junit-jupiter-api-5.9.2.jar:junit-jupiter-engine-5.9.2.jar src/test/java/com/banking/model/*.java
```

## Exception Handling

### InvalidAccountException
Custom exception thrown for:
- Invalid data member values during construction
- Validation failures during operations
- Business rule violations (minimum balance, withdrawal limits, etc.)

```java
try {
    SavingsAccount account = new SavingsAccount("123", "Invalid", -1000, "ABC");
} catch (InvalidAccountException e) {
    System.out.println("Error: " + e.getMessage());
}
```

## Validation Summary

| Validation | Account | Savings | Current |
|-----------|---------|---------|---------|
| Account Number | ✓ 10-15 digits | Inherited | Inherited |
| Holder Name | ✓ 3-50 chars, letters | Inherited | Inherited |
| Balance | ✓ Non-negative | ✓ Min 5000 | ✓ Min 10000 |
| IFSC Code | ✓ ABCD0XXXXXX | Inherited | Inherited |
| Interest | Abstract | ✓ 4% annual | ✗ None |
| Overdraft | ✗ None | ✗ None | ✓ Up to 50000 |
| Withdrawal Limit | ✗ Unlimited | ✓ Max 5/month | ✗ Unlimited |
| Maintenance Fee | ✗ None | ✗ None | ✓ 100/month |

## Design Patterns Used

1. **Abstract Factory Pattern** - Account is an abstract base class
2. **Template Method Pattern** - Common validation in Account base class
3. **Encapsulation** - Private data members with controlled access
4. **Exception Handling** - Custom exceptions for validation errors

## Future Enhancements

- [ ] Persistent storage (Database integration)
- [ ] Transaction history tracking
- [ ] Statement generation
- [ ] Multi-currency support
- [ ] Mobile/Web API
- [ ] Transaction notifications
- [ ] Loan management
- [ ] Investment products

## Dependencies

- **JUnit 5** - For unit testing
- **Java 11+** - Minimum Java version
- **Maven 3.6+** - Build tool

## Author

Java Banking Application Development Team

## License

MIT License - Feel free to use for learning and development purposes.

## Validation Examples

### Valid Creation

```java
// Savings Account
SavingsAccount savings = new SavingsAccount(
    "1234567890",          // Valid account number (10 digits)
    "John Doe",            // Valid name (8 characters)
    10000.0,               // Valid balance (≥ 5000)
    "SBIN0012345"          // Valid IFSC code
);

// Current Account
CurrentAccount current = new CurrentAccount(
    "9876543210",          // Valid account number (10 digits)
    "ABC Corporation",     // Valid name (15 characters)
    50000.0,               // Valid balance (≥ 10000)
    "HDFC0067890"          // Valid IFSC code
);
```

### Invalid Creation Examples

```java
// Invalid account number (9 digits)
new SavingsAccount("123456789", "John Doe", 10000.0, "SBIN0012345");  // ✗

// Invalid holder name (special characters)
new SavingsAccount("1234567890", "John@Doe", 10000.0, "SBIN0012345");  // ✗

// Balance below minimum for Savings
new SavingsAccount("1234567890", "John Doe", 3000.0, "SBIN0012345");   // ✗

// Invalid IFSC code format
new SavingsAccount("1234567890", "John Doe", 10000.0, "SBIN1234567");  // ✗
```
