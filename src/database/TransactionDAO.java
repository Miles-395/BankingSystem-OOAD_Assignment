package database;

import model.Transaction;
import model.TransactionType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/** Saves and loads the transaction history using JDBC. */
public class TransactionDAO implements DataAccessObject<Transaction> {

    @Override
    public void save(Transaction t) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            save(conn, t);
        }
    }

    /**
     * OVERLOADED version of save that uses a connection we already have.
     * AccountDAO uses this so the balance and the transaction are saved together.
     */
    public void save(Connection conn, Transaction t) throws SQLException {
        String sql = "INSERT INTO transactions (transaction_id, account_number, transaction_type, amount, "
                + "balance_after, transaction_date, description) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, t.getTransactionId());
            ps.setString(2, t.getAccountNumber());
            ps.setString(3, t.getType().name());
            ps.setDouble(4, t.getAmount());
            ps.setDouble(5, t.getBalanceAfter());
            ps.setTimestamp(6, Timestamp.valueOf(t.getDate()));
            ps.setString(7, t.getDescription());
            ps.executeUpdate();
        }
    }

    @Override
    public Transaction findById(String transactionId) throws SQLException {
        List<Transaction> list = runQuery("SELECT * FROM transactions WHERE transaction_id = ?", transactionId);
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public List<Transaction> findAll() throws SQLException {
        return runQuery("SELECT * FROM transactions ORDER BY transaction_date DESC", null);
    }

    /** All transactions for one account, newest first. */
    public List<Transaction> findByAccount(String accountNumber) throws SQLException {
        return runQuery("SELECT * FROM transactions WHERE account_number = ? ORDER BY transaction_date DESC",
                accountNumber);
    }

    /** Only the description of a transaction may be changed. */
    @Override
    public void update(Transaction t) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "UPDATE transactions SET description = ? WHERE transaction_id = ?")) {
            ps.setString(1, t.getDescription());
            ps.setString(2, t.getTransactionId());
            ps.executeUpdate();
        }
    }

    @Override
    public boolean delete(String transactionId) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM transactions WHERE transaction_id = ?")) {
            ps.setString(1, transactionId);
            return ps.executeUpdate() > 0;
        }
    }

    /** Runs a SELECT (with at most one ? parameter) and turns each row into a Transaction. */
    private List<Transaction> runQuery(String sql, String parameter) throws SQLException {
        List<Transaction> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (parameter != null) {
                ps.setString(1, parameter);
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Transaction(
                        rs.getString("transaction_id"),
                        rs.getString("account_number"),
                        rs.getTimestamp("transaction_date").toLocalDateTime(),
                        TransactionType.valueOf(rs.getString("transaction_type")),
                        rs.getDouble("amount"),
                        rs.getDouble("balance_after"),
                        rs.getString("description")));
            }
        }
        return list;
    }
}

