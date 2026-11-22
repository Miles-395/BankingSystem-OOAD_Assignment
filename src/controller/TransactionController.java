package controller;

import database.AccountDAO;
import database.TransactionDAO;
import model.Account;
import model.BankTeller;
import model.BankingException;
import model.Money;
import model.Transaction;
import model.ValidationException;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Handles Make Deposit, Make Withdrawal and Transfer Money for TransactionView. */
public class TransactionController {
    private final AccountDAO accountDAO = new AccountDAO();
    private final TransactionDAO transactionDAO = new TransactionDAO();
    private final SessionManager session;

    public TransactionController(SessionManager session) {
        this.session = session;
    }

    /**
     * Follows the Deposit sequence diagram:
     * initiateDeposit, fetchAccount, depositAmount (updates balance, creates Transaction)
     * then save the account and transaction and return a success message with the new balance.
     */
    public String initiateDeposit(String accountNumber, String amountText) throws BankingException, SQLException {
        BankTeller teller = session.getCurrentTeller();
        double amount = InputValidator.parseAmount(amountText, "Amount");
        Account account = fetchAccount(accountNumber);

        Transaction transaction = teller.deposit(account, amount);

        accountDAO.saveChanges(listOf(account), listOf(transaction));
        return "Deposit successful. New balance: " + Money.format(account.getBalance());
    }

    public String withdraw(String accountNumber, String amountText) throws BankingException, SQLException {
        BankTeller teller = session.getCurrentTeller();
        double amount = InputValidator.parseAmount(amountText, "Amount");
        Account account = fetchAccount(accountNumber);

        Transaction transaction = teller.withdraw(account, amount);

        accountDAO.saveChanges(listOf(account), listOf(transaction));
        return "Withdrawal successful. New balance: " + Money.format(account.getBalance());
    }

    public String transfer(String fromNumber, String toNumber, String amountText)
            throws BankingException, SQLException {
        BankTeller teller = session.getCurrentTeller();
        double amount = InputValidator.parseAmount(amountText, "Amount");
        String from = InputValidator.requireText(fromNumber, "From account");
        String to = InputValidator.requireText(toNumber, "To account");
        if (from.equals(to)) {
            throw new ValidationException("Choose two different accounts.");
        }

        Account source = fetchAccount(from);
        // If the same customer owns both accounts, use the account object we already loaded
        Account target = null;
        for (Account a : source.getOwner().getAccounts()) {
            if (a.getAccountNumber().equals(to)) {
                target = a;
            }
        }
        if (target == null) {
            target = fetchAccount(to);
        }

        Transaction[] pair = teller.transferFunds(source, target, amount);

        List<Account> accounts = new ArrayList<>();
        accounts.add(source);
        accounts.add(target);
        List<Transaction> transactions = new ArrayList<>();
        transactions.add(pair[0]);
        transactions.add(pair[1]);
        accountDAO.saveChanges(accounts, transactions);
        return "Transferred " + Money.format(amount) + " from " + from + " to " + to + ".";
    }

    /** Transaction history of one account, newest first. */
    public List<Transaction> getHistory(String accountNumber) throws SQLException {
        if (accountNumber == null) {
            return new ArrayList<>();
        }
        return transactionDAO.findByAccount(accountNumber);
    }

    private Account fetchAccount(String accountNumber) throws ValidationException, SQLException {
        String number = InputValidator.requireText(accountNumber, "Account number");
        Account account = accountDAO.findById(number);
        if (account == null) {
            throw new ValidationException("Account " + number + " was not found.");
        }
        return account;
    }

    /** OVERLOADED helpers that put one item in a list. */
    private List<Account> listOf(Account account) {
        List<Account> list = new ArrayList<>();
        list.add(account);
        return list;
    }

    private List<Transaction> listOf(Transaction transaction) {
        List<Transaction> list = new ArrayList<>();
        list.add(transaction);
        return list;
    }
}

