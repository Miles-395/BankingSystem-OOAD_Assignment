package model;

/**
 * A bank teller (staff member) who logs in and serves customers.
 * This is the "Bank Teller" actor from the use case diagram.
 */
public class BankTeller {
    private String staffId;
    private String fullName;
    private String passwordHash; // we never store the real password, only a hash of it

    public BankTeller(String staffId, String fullName, String passwordHash) {
        if (staffId == null || staffId.isBlank()) {
            throw new IllegalArgumentException("Staff id is required.");
        }
        this.staffId = staffId.trim();
        this.fullName = fullName;
        this.passwordHash = passwordHash;
    }

    /** Create Account use case: links a new account to its customer. */
    public void createAccount(Customer customer, Account account) throws BankingException {
        if (!customer.canOpen(account.getAccountType())) {
            throw new BankingException(customer.getCustomerType().getLabel() + " customers cannot open a "
                    + account.getAccountType().getLabel() + " account.");
        }
        customer.addAccount(account);
    }

    /** Make Deposit use case. */
    public Transaction deposit(Account account, double amount) throws BankingException {
        return account.deposit(amount, "Deposit by teller " + staffId);
    }

    /** Make Withdrawal use case. */
    public Transaction withdraw(Account account, double amount) throws BankingException {
        return account.withdraw(amount, "Withdrawal by teller " + staffId);
    }

    /** Transfer Money use case. */
    public Transaction[] transferFunds(Account from, Account to, double amount) throws BankingException {
        return from.transferTo(to, amount);
    }

    public String getStaffId() {
        return staffId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    @Override
    public String toString() {
        return fullName + " (" + staffId + ")";
    }
}

