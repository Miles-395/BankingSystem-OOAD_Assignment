package controller;

import database.AccountDAO;
import model.Account;
import model.AccountStatus;
import model.BankTeller;
import model.BankingException;
import model.Interest;
import model.Money;
import model.Transaction;
import model.ValidationException;

import java.sql.SQLException;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/**
 * Pays monthly interest: 5% for Investment accounts and 0.05% for Savings accounts.
 * This uses POLYMORPHISM: we only check "is this account an Interest?" and call payInterest().
 * Each account type uses its own rate.
 */
public class InterestController {
    private final AccountDAO accountDAO = new AccountDAO();
    private final SessionManager session;

    public InterestController(SessionManager session) {
        this.session = session;
    }

    /** Active accounts that earn interest (Savings and Investment). */
    public List<Account> getInterestAccounts() throws SQLException {
        List<Account> list = new ArrayList<>();
        for (Account account : accountDAO.findAll()) {
            if (account instanceof Interest && account.getStatus() == AccountStatus.ACTIVE) {
                list.add(account);
            }
        }
        return list;
    }

    public boolean isPaid(YearMonth month) throws SQLException {
        return accountDAO.interestAlreadyPaid(month.toString());
    }

    public String payMonthlyInterest(YearMonth month) throws BankingException, SQLException {
        BankTeller teller = session.getCurrentTeller();
        if (month == null) {
            throw new ValidationException("Please choose a month.");
        }
        if (month.isAfter(YearMonth.now())) {
            throw new ValidationException("Interest cannot be paid for a future month.");
        }
        if (isPaid(month)) {
            throw new ValidationException("Interest for " + month + " has already been paid.");
        }

        List<Account> paidAccounts = new ArrayList<>();
        List<Transaction> transactions = new ArrayList<>();
        double total = 0;
        for (Account account : accountDAO.findAll()) {
            if (account instanceof Interest) {
                Transaction t = ((Interest) account).payInterest();
                if (t != null) {
                    paidAccounts.add(account);
                    transactions.add(t);
                    total += t.getAmount();
                }
            }
        }
        total = Money.round(total);
        accountDAO.saveInterestPayments(month.toString(), teller.getStaffId(), total, paidAccounts, transactions);
        return "Interest for " + month + " paid to " + paidAccounts.size() + " accounts. Total: " + Money.format(total);
    }
}
