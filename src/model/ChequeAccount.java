package model;


import java.time.LocalDate;

/**
 * Cheque account: used for salary payments. Deposits and withdrawals of any amount are
 * allowed, and it can only be opened by a working person who gives their employer's
 * name and address.
 * <p>
 * Note: the class diagram labels these fields customerName / customerAddress. The
 * assignment text says they hold where the customer works, so they are named
 * employerName / employerAddress here.
 */
public class ChequeAccount extends Account {
    private String employerName;
    private String employerAddress;

    public ChequeAccount(String accountNumber, Customer owner, String branchName,
                         String employerName, String employerAddress) {
        super(accountNumber, owner, branchName);
        setEmployment(employerName, employerAddress);
    }

    public ChequeAccount(String accountNumber, Customer owner, String branchName, double balance,
                         AccountStatus status, LocalDate dateOpened, String employerName, String employerAddress) {
        super(accountNumber, owner, branchName, balance, status, dateOpened);
        setEmployment(employerName, employerAddress);
    }

    @Override
    public AccountType getAccountType() {
        return AccountType.CHEQUE;
    }

    @Override
    public String getFeatures() {
        return "Salary account. Deposits and withdrawals of any amount. Employer: " + employerName + ".";
    }

    /**
     * OVERRIDES Account.deposit(double): a plain deposit into a cheque account is
     * recorded as a deposit "via cheque account" so statements read clearly.
     */
    @Override
    public Transaction deposit(double amount) throws BankingException {
        return deposit(amount, "Cash deposit (cheque account)");
    }

    /** Credits a salary payment from the customer's employer. */
    public Transaction depositSalary(double amount) throws BankingException {
        return deposit(amount, "Salary from " + employerName);
    }

    /**
     * OVERRIDES Account.withdraw(double): cheque withdrawals are labelled as such on the
     * statement; the actual rules (active account, enough funds) are inherited.
     */
    @Override
    public Transaction withdraw(double amount) throws BankingException {
        return withdraw(amount, "Cash withdrawal (cheque account)");
    }

    public final void setEmployment(String employerName, String employerAddress) {
        if (employerName == null || employerName.isBlank()
                || employerAddress == null || employerAddress.isBlank()) {
            throw new IllegalArgumentException(
                    "A Cheque account needs the employer's company name and address.");
        }
        this.employerName = employerName.trim();
        this.employerAddress = employerAddress.trim();
    }

    public String getEmployerName() {
        return employerName;
    }

    public String getEmployerAddress() {
        return employerAddress;
    }
}

