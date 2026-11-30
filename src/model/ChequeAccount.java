package model;

import java.time.LocalDate;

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

    @Override
    public Transaction deposit(double amount) throws BankingException {
        return deposit(amount, "Cash deposit (cheque account)");
    }

    /** Credits a salary payment from the customer's employer. */
    public Transaction depositSalary(double amount) throws BankingException {
        return deposit(amount, "Salary from " + employerName);
    }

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

