package database;

import model.Account;
import model.AccountStatus;
import model.ChequeAccount;
import model.Customer;
import model.InvestmentAccount;
import model.SavingsAccount;
import model.Transaction;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Saves and loads accounts using JDBC.
 * Savings, Investment and Cheque accounts are all stored in one "accounts" table;
 * the account_type column says which kind each row is.
 */
public class AccountDAO implements DataAccessObject<Account> {
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final TransactionDAO transactionDAO = new TransactionDAO();

    // ------------------------------------------------------------ Create

    @Override
    public void save(Account account) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            insert(conn, account);
        }
    }

    /** Saves a new account and its opening deposit together (both or neither). */
    public void saveNewAccount(Account account, List<Transaction> openingTransactions) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false); // start a database transaction
            try {
                insert(conn, account);
                for (Transaction t : openingTransactions) {
                    transactionDAO.save(conn, t);
                }
                conn.commit();         // everything worked: save it
            } catch (SQLException e) {
                conn.rollback();       // something failed: undo everything
                throw e;
            }
        }
    }

    private void insert(Connection conn, Account account) throws SQLException {
        String sql = "INSERT INTO accounts (account_number, customer_id, account_type, balance, branch_name, "
                + "status, date_opened, employer_name, employer_address) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, account.getAccountNumber());
        ps.setString(2, account.getOwner().getCustomerId());
        ps.setString(3, account.getAccountType().name());
        ps.setDouble(4, account.getBalance());
        ps.setString(5, account.getBranchName());
        ps.setString(6, account.getStatus().name());
        ps.setDate(7, Date.valueOf(account.getDateOpened()));
        setEmployer(ps, 8, account);
        ps.executeUpdate();
    }

    // ------------------------------------------------------------ Read

    /**
     * Finds an account by its number. The owner is loaded with all of their accounts,
     * and the matching account is returned (null if not found).
     */
    @Override
    public Account findById(String accountNumber) throws SQLException {
        if (accountNumber == null) {
            return null;
        }
        String number = accountNumber.trim();
        String customerId = null;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT customer_id FROM accounts WHERE account_number = ?")) {
            ps.setString(1, number);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                customerId = rs.getString(1);
            }
        }
        if (customerId == null) {
            return null;
        }
        Customer owner = customerDAO.findById(customerId);
        for (Account account : owner.getAccounts()) {
            if (account.getAccountNumber().equals(number)) {
                return account;
            }
        }
        return null;
    }

    @Override
    public List<Account> findAll() throws SQLException {
        List<Account> accounts = new ArrayList<>();
        for (Customer customer : customerDAO.findAll()) {
            accounts.addAll(customer.getAccounts());
        }
        return accounts;
    }

    public List<Account> findByCustomer(String customerId) throws SQLException {
        Customer customer = customerDAO.findById(customerId);
        if (customer == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(customer.getAccounts());
    }

    /** Makes the next account number, starting at 1000000001. */
    public String nextAccountNumber() throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT MAX(account_number) FROM accounts")) {
            ResultSet rs = ps.executeQuery();
            long next = 1000000001L;
            if (rs.next() && rs.getString(1) != null) {
                next = Long.parseLong(rs.getString(1)) + 1;
            }
            return String.valueOf(next);
        }
    }

    // ------------------------------------------------------------ Update

    @Override
    public void update(Account account) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            update(conn, account);
        }
    }

    /** OVERLOADED version of update that uses a connection we already have. */
    public void update(Connection conn, Account account) throws SQLException {
        String sql = "UPDATE accounts SET balance = ?, branch_name = ?, status = ?, employer_name = ?, "
                + "employer_address = ? WHERE account_number = ?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setDouble(1, account.getBalance());
        ps.setString(2, account.getBranchName());
        ps.setString(3, account.getStatus().name());
        setEmployer(ps, 4, account);
        ps.setString(6, account.getAccountNumber());
        if (ps.executeUpdate() == 0) {
            throw new SQLException("Account " + account.getAccountNumber() + " does not exist.");
        }
    }

    /**
     * "updateAccountState and Save Transaction History" from the Deposit sequence diagram.
     * The new balances and the transactions are saved together: if one part fails, nothing is saved.
     */
    public void saveChanges(List<Account> accounts, List<Transaction> transactions) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                for (Account account : accounts) {
                    update(conn, account);
                }
                for (Transaction t : transactions) {
                    transactionDAO.save(conn, t);
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // ------------------------------------------------------------ Monthly interest

    /** Checks if interest was already paid for a month, e.g. "2026-11". */
    public boolean interestAlreadyPaid(String month) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM interest_runs WHERE period = ?")) {
            ps.setString(1, month);
            return ps.executeQuery().next();
        }
    }

    /** Saves the interest payments and remembers that this month has been paid. */
    public void saveInterestPayments(String month, String staffId, double totalPaid,
                                     List<Account> accounts, List<Transaction> transactions) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                for (Account account : accounts) {
                    update(conn, account);
                }
                for (Transaction t : transactions) {
                    transactionDAO.save(conn, t);
                }
                PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO interest_runs (period, run_date, staff_id, total_paid) VALUES (?, ?, ?, ?)");
                ps.setString(1, month);
                ps.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
                ps.setString(3, staffId);
                ps.setDouble(4, totalPaid);
                ps.executeUpdate();
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // ------------------------------------------------------------ Delete

    @Override
    public boolean delete(String accountNumber) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM accounts WHERE account_number = ?")) {
            ps.setString(1, accountNumber);
            return ps.executeUpdate() > 0;
        }
    }

    // ------------------------------------------------------------ helpers

    /** Turns one row of the accounts table into the right kind of Account object. */
    public static Account makeAccount(ResultSet rs, Customer owner) throws SQLException {
        String number = rs.getString("account_number");
        String type = rs.getString("account_type");
        double balance = rs.getDouble("balance");
        String branch = rs.getString("branch_name");
        AccountStatus status = AccountStatus.valueOf(rs.getString("status"));
        LocalDate opened = rs.getDate("date_opened").toLocalDate();

        if (type.equals("SAVINGS")) {
            return new SavingsAccount(number, owner, branch, balance, status, opened);
        } else if (type.equals("INVESTMENT")) {
            return new InvestmentAccount(number, owner, branch, balance, status, opened);
        } else {
            return new ChequeAccount(number, owner, branch, balance, status, opened,
                    rs.getString("employer_name"), rs.getString("employer_address"));
        }
    }

    /** Only Cheque accounts have employer details; for the others these columns are left empty. */
    private void setEmployer(PreparedStatement ps, int index, Account account) throws SQLException {
        if (account instanceof ChequeAccount) {
            ChequeAccount cheque = (ChequeAccount) account;
            ps.setString(index, cheque.getEmployerName());
            ps.setString(index + 1, cheque.getEmployerAddress());
        } else {
            ps.setString(index, null);
            ps.setString(index + 1, null);
        }
    }
}

