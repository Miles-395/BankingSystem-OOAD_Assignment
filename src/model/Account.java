package model;


import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Abstract base class for every bank account (ABSTRACTION).
 * <p>
 * Fields are private and only changed through deposit/withdraw (ENCAPSULATION), so the
 * balance can never be set to an invalid value from outside. Subclasses (Savings,
 * Investment, Cheque) INHERIT the common behaviour and OVERRIDE what differs.
 * <p>
 * The account follows the BS State Machine: it is created as PENDING_ACTIVATION, becomes
 * ACTIVE once the minimum opening deposit is in, and ends as CLOSED.
 */
public abstract class Account {
    private final String accountNumber;
    private final Customer owner;
    private double balance;
    private String branchName;
    private AccountStatus status;
    private final LocalDate dateOpened;
    private final List<Transaction> transactions = new ArrayList<>();

    /** Constructor for a brand-new account: zero balance, pending activation. */
    protected Account(String accountNumber, Customer owner, String branchName) {
        this(accountNumber, owner, branchName, 0.0, AccountStatus.PENDING_ACTIVATION, LocalDate.now());
    }

    /** Overloaded constructor used when an existing account is loaded from the database. */
    protected Account(String accountNumber, Customer owner, String branchName, double balance,
                      AccountStatus status, LocalDate dateOpened) {
        if (accountNumber == null || accountNumber.isBlank()) {
            throw new IllegalArgumentException("Account number is required.");
        }
        // "An account cannot exist without being held by a customer."
        this.owner = Objects.requireNonNull(owner, "An account must be held by a customer.");
        if (branchName == null || branchName.isBlank()) {
            throw new IllegalArgumentException("Branch name is required.");
        }
        if (balance < 0) {
            throw new IllegalArgumentException("Balance cannot be negative.");
        }
        this.accountNumber = accountNumber.trim();
        this.branchName = branchName.trim();
        this.balance = Money.round(balance);
        this.status = Objects.requireNonNull(status, "status");
        this.dateOpened = dateOpened == null ? LocalDate.now() : dateOpened;
    }

    // ------------------------------------------------------------------ abstract / overridable

    /** @return which kind of account this is. */
    public abstract AccountType getAccountType();

    /** @return a short, human readable list of the account's rules (shown in the GUI). */
    public abstract String getFeatures();

    /** @return the deposit needed before the account becomes ACTIVE. Investment overrides this. */
    public double getMinimumOpeningDeposit() {
        return 0.0;
    }

    /** @return whether money may ever be taken out of this account type. Savings overrides this. */
    public boolean allowsWithdrawals() {
        return true;
    }

    // ------------------------------------------------------------------ deposits (OVERLOADED)

    /** Deposits cash into the account. */
    public Transaction deposit(double amount) throws BankingException {
        return deposit(amount, TransactionType.DEPOSIT, "Cash deposit");
    }

    /** Deposits money with a custom description (OVERLOADED version of deposit). */
    public Transaction deposit(double amount, String description) throws BankingException {
        return deposit(amount, TransactionType.DEPOSIT, description);
    }

    /**
     * The single place where money comes in. Updates the balance, creates the
     * Transaction (as in the Deposit sequence diagram) and activates the account
     * when the minimum opening deposit has been reached.
     */
    protected Transaction deposit(double amount, TransactionType type, String description)
            throws BankingException {
        if (status == AccountStatus.CLOSED) {
            throw new AccountStateException("Account " + accountNumber + " is closed.");
        }
        validateAmount(amount);
        balance = Money.round(balance + amount);
        Transaction transaction = createTransaction(type, amount, description);
        activateIfEligible();
        return transaction;
    }

    // ------------------------------------------------------------------ withdrawals (OVERLOADED)

    /** Withdraws cash from the account. */
    public Transaction withdraw(double amount) throws BankingException {
        return withdraw(amount, TransactionType.WITHDRAWAL, "Cash withdrawal");
    }

    /** Withdraws money with a custom description (OVERLOADED version of withdraw). */
    public Transaction withdraw(double amount, String description) throws BankingException {
        return withdraw(amount, TransactionType.WITHDRAWAL, description);
    }

    /** The single place where money goes out. SavingsAccount overrides this to forbid it. */
    protected Transaction withdraw(double amount, TransactionType type, String description)
            throws BankingException {
        ensureActive("withdraw from");
        validateAmount(amount);
        if (amount > balance) {
            throw new InsufficientFundsException(balance, Money.round(amount));
        }
        balance = Money.round(balance - amount);
        return createTransaction(type, amount, description);
    }

    // ------------------------------------------------------------------ transfers

    /**
     * Moves money from this account to another. All checks are done before any balance
     * changes, so a failed transfer never leaves one side half-updated.
     *
     * @return the two transactions: [0] = money out of this account, [1] = money into the target
     */
    public Transaction[] transferTo(Account target, double amount) throws BankingException {
        Objects.requireNonNull(target, "target account");
        if (target == this || target.getAccountNumber().equals(accountNumber)) {
            throw new BankingException("Cannot transfer to the same account.");
        }
        if (target.getStatus() == AccountStatus.CLOSED) {
            throw new AccountStateException("Destination account " + target.getAccountNumber() + " is closed.");
        }
        validateAmount(amount);
        Transaction out = withdraw(amount, TransactionType.TRANSFER_OUT,
                "Transfer to " + target.getAccountNumber());
        Transaction in = target.deposit(amount, TransactionType.TRANSFER_IN,
                "Transfer from " + accountNumber);
        return new Transaction[]{out, in};
    }

    // ------------------------------------------------------------------ lifecycle

    /** Moves PENDING_ACTIVATION to ACTIVE once the balance reaches the minimum opening deposit. */
    protected void activateIfEligible() {
        if (status == AccountStatus.PENDING_ACTIVATION && balance >= getMinimumOpeningDeposit()) {
            status = AccountStatus.ACTIVE;
        }
    }

    /** ACTIVE or PENDING_ACTIVATION to CLOSED. A closed account accepts no further transactions. */
    public void close() throws AccountStateException {
        if (status == AccountStatus.CLOSED) {
            throw new AccountStateException("Account " + accountNumber + " is already closed.");
        }
        status = AccountStatus.CLOSED;
    }

    // ------------------------------------------------------------------ helpers

    /** Lets subclasses credit interest through the normal deposit path. */
    protected Transaction creditInterest(double interest, String description) throws BankingException {
        return deposit(interest, TransactionType.INTEREST, description);
    }

    protected void ensureActive(String action) throws AccountStateException {
        if (status != AccountStatus.ACTIVE) {
            throw new AccountStateException("Cannot " + action + " account " + accountNumber
                    + " because it is " + status.getLabel() + ".");
        }
    }

    protected void validateAmount(double amount) throws InvalidAmountException {
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0) {
            throw new InvalidAmountException("Amount must be greater than zero.");
        }
        if (Math.abs(amount * 100 - Math.round(amount * 100)) > 1e-6) {
            throw new InvalidAmountException("Amount cannot have more than two decimal places.");
        }
    }

    private Transaction createTransaction(TransactionType type, double amount, String description) {
        Transaction transaction = new Transaction(accountNumber, type, amount, balance, description);
        transactions.add(transaction);
        return transaction;
    }

    // ------------------------------------------------------------------ getters / setters

    public String getAccountNumber() {
        return accountNumber;
    }

    public Customer getOwner() {
        return owner;
    }

    public double getBalance() {
        return balance;
    }

    public String getBranchName() {
        return branchName;
    }

    public void setBranchName(String branchName) {
        if (branchName == null || branchName.isBlank()) {
            throw new IllegalArgumentException("Branch name is required.");
        }
        this.branchName = branchName.trim();
    }

    public AccountStatus getStatus() {
        return status;
    }

    public LocalDate getDateOpened() {
        return dateOpened;
    }

    /** @return the transactions made on this object since it was created or loaded (read-only). */
    public List<Transaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    @Override
    public String toString() {
        return accountNumber + " - " + getAccountType().getLabel() + " (" + owner.getDisplayName() + ")";
    }
}

