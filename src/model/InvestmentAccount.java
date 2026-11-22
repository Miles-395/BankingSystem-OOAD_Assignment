package model;


import java.time.LocalDate;

/**
 * Investment account: earns 5% interest per month, allows deposits and withdrawals,
 * and can only be opened with an initial deposit of at least BWP 500.00.
 */
public class InvestmentAccount extends Account implements Interest {
    /** 5% per month, expressed as a fraction. */
    public static final double INTEREST_RATE = 0.05;
    public static final double MIN_INITIAL_DEPOSIT = 500.00;

    public InvestmentAccount(String accountNumber, Customer owner, String branchName) {
        super(accountNumber, owner, branchName);
    }

    public InvestmentAccount(String accountNumber, Customer owner, String branchName, double balance,
                             AccountStatus status, LocalDate dateOpened) {
        super(accountNumber, owner, branchName, balance, status, dateOpened);
    }

    @Override
    public AccountType getAccountType() {
        return AccountType.INVESTMENT;
    }

    @Override
    public String getFeatures() {
        return "Deposits and withdrawals allowed. Earns 5% interest per month. Opens with at least " + Money.format(MIN_INITIAL_DEPOSIT) + ".";
    }

    /** OVERRIDES Account: stays Pending Activation until BWP 500 has been deposited. */
    @Override
    public double getMinimumOpeningDeposit() {
        return MIN_INITIAL_DEPOSIT;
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
        return creditInterest(interest, "Monthly investment interest @ 5%");
    }
}

