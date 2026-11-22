package model;


import java.time.LocalDate;

/**
 * Savings account: earns 0.05% interest per month and does NOT allow withdrawals.
 * <p>
 * Note: the class diagram shows interestRate = 0.05. The assignment text says
 * "0.05% monthly", so the stored fraction is 0.0005 (0.05 / 100).
 */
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

    /**
     * OVERRIDES Account.withdraw(): savings accounts never allow money out. Because every
     * public withdraw and transferTo goes through this method, the rule cannot be bypassed.
     */
    @Override
    protected Transaction withdraw(double amount, TransactionType type, String description)
            throws BankingException {
        throw new WithdrawalNotAllowedException(
                "Withdrawals and transfers out are not allowed on Savings account " + getAccountNumber() + ".");
    }

    // ------------------------------------------------------------------ Interest interface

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

