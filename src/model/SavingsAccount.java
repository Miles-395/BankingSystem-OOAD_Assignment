package model;


import java.time.LocalDate;

public class SavingsAccount extends Account implements Interest {
    /** 0.05% per month, expressed as a fraction. */
    public static final double INTEREST_RATE = 0.0005;

    public SavingsAccount(String accountNumber, Customer owner, String branchName) {
        super(accountNumber, owner, branchName);
    }

    public SavingsAccount(String accountNumber, Customer owner, String branchName, double balance,
                          AccountStatus status, LocalDate dateOpened) {
        super(accountNumber, owner, branchName, balance, status, dateOpened);
    }

    @Override
    public AccountType getAccountType() {
        return AccountType.SAVINGS;
    }

    @Override
    public String getFeatures() {
        return "Deposits only, no withdrawals. Earns 0.05% interest per month.";
    }

    @Override
    public boolean allowsWithdrawals() {
        return false;
    }

    @Override
    protected Transaction withdraw(double amount, TransactionType type, String description)
            throws BankingException {
        throw new WithdrawalNotAllowedException(
                "Withdrawals and transfers out are not allowed on Savings account " + getAccountNumber() + ".");
    }

    @Override
    public double getInterestRate() {
        return INTEREST_RATE;
    }

    @Override
    public double calculateInterest() {
        return Money.round(getBalance() * INTEREST_RATE);
    }

    @Override
    public Transaction payInterest() throws BankingException {
        double interest = calculateInterest();
        // Only active accounts with some interest due get paid
        if (getStatus() != AccountStatus.ACTIVE || interest <= 0) {
            return null;
        }
        return creditInterest(interest, "Monthly savings interest @ 0.05%");
    }
}

