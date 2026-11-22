package controller;

import database.AccountDAO;
import database.CustomerDAO;
import model.Account;
import model.AccountFactory;
import model.AccountStatus;
import model.AccountType;
import model.BankTeller;
import model.BankingException;
import model.Customer;
import model.InvestmentAccount;
import model.Transaction;
import model.ValidationException;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Handles opening and closing accounts (Create Account use case) for AccountView. */
public class AccountController {
    private final AccountDAO accountDAO = new AccountDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final SessionManager session;

    public AccountController(SessionManager session) {
        this.session = session;
    }

    /**
     * Opens a new account for a customer and returns it.
     * Investment accounts need an initial deposit of at least BWP 500 ("Make initial deposit").
     * Cheque accounts need the employer's name and address ("Provide Employment Information").
     */
    public Account openAccount(String customerId, AccountType type, String branchName, String initialDepositText,
                               String employerName, String employerAddress) throws BankingException, SQLException {
        BankTeller teller = session.getCurrentTeller();

        // 1. Check the input
        if (customerId == null) {
            throw new ValidationException("Please choose a customer.");
        }
        if (type == null) {
            throw new ValidationException("Please choose an account type.");
        }
        String branch = InputValidator.requireText(branchName, "Branch name");
        double initialDeposit = InputValidator.parseOptionalAmount(initialDepositText, "Initial deposit");

        Customer customer = customerDAO.findById(customerId);
        if (customer == null) {
            throw new ValidationException("Customer " + customerId + " was not found.");
        }
        if (!customer.canOpen(type)) {
            throw new ValidationException("A company cannot open a Cheque account. "
                    + "Cheque accounts are salary accounts for working individuals.");
        }
        if (type == AccountType.INVESTMENT && initialDeposit < InvestmentAccount.MIN_INITIAL_DEPOSIT) {
            throw new ValidationException("An Investment account needs an initial deposit of at least BWP 500.00.");
        }
        if (type == AccountType.CHEQUE) {
            InputValidator.requireText(employerName, "Employer (company) name");
            InputValidator.requireText(employerAddress, "Employer (company) address");
        }

        // 2. Create the right kind of account (the factory decides which subclass)
        Account account = AccountFactory.create(type, accountDAO.nextAccountNumber(), customer, branch,
                employerName, employerAddress);
        teller.createAccount(customer, account);

        // 3. Make the opening deposit, if there is one
        List<Transaction> opening = new ArrayList<>();
        if (initialDeposit > 0) {
            opening.add(account.deposit(initialDeposit, "Opening deposit"));
        }

        // 4. Save the account and its deposit
        accountDAO.saveNewAccount(account, opening);
        return account;
    }

    /** Close Account (the last step in the state machine). */
    public String closeAccount(String accountNumber) throws BankingException, SQLException {
        session.getCurrentTeller();
        Account account = findAccount(accountNumber);
        account.close();
        accountDAO.update(account);
        return "Account " + account.getAccountNumber() + " has been closed.";
    }

    public List<Account> getAllAccounts() throws SQLException {
        return accountDAO.findAll();
    }

    /** Accounts that are not closed, for the Transactions screen. */
    public List<Account> getOpenAccounts() throws SQLException {
        List<Account> open = new ArrayList<>();
        for (Account account : accountDAO.findAll()) {
            if (account.getStatus() != AccountStatus.CLOSED) {
                open.add(account);
            }
        }
        return open;
    }

    public Account findAccount(String accountNumber) throws ValidationException, SQLException {
        String number = InputValidator.requireText(accountNumber, "Account number");
        Account account = accountDAO.findById(number);
        if (account == null) {
            throw new ValidationException("Account " + number + " was not found.");
        }
        return account;
    }

    /** Counts customers and accounts for the Overview screen. */
    public BankSummary getSummary() throws SQLException {
        BankSummary summary = new BankSummary();
        List<Customer> customers = customerDAO.findAll();
        summary.customers = customers.size();
        for (Customer customer : customers) {
            for (Account account : customer.getAccounts()) {
                summary.accounts++;
                if (account.getStatus() == AccountStatus.ACTIVE) {
                    summary.activeAccounts++;
                } else if (account.getStatus() == AccountStatus.PENDING_ACTIVATION) {
                    summary.pendingAccounts++;
                }
                if (account.getAccountType() == AccountType.SAVINGS) {
                    summary.savingsAccounts++;
                } else if (account.getAccountType() == AccountType.INVESTMENT) {
                    summary.investmentAccounts++;
                } else {
                    summary.chequeAccounts++;
                }
                if (account.getStatus() != AccountStatus.CLOSED) {
                    summary.totalDeposits += account.getBalance();
                }
            }
        }
        return summary;
    }
}

