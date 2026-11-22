package database;

import model.BankTeller;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Saves and loads bank tellers (staff logins) using JDBC. */
public class BankTellerDAO implements DataAccessObject<BankTeller> {

    @Override
    public void save(BankTeller teller) throws SQLException {
        String sql = "INSERT INTO bank_tellers (staff_id, full_name, password_hash) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, teller.getStaffId());
            ps.setString(2, teller.getFullName());
            ps.setString(3, teller.getPasswordHash());
            ps.executeUpdate();
        }
    }

    /** "queryUserCredentials(staffId)" from the Login sequence diagram. */
    public BankTeller queryUserCredentials(String staffId) throws SQLException {
        return findById(staffId);
    }

    @Override
    public BankTeller findById(String staffId) throws SQLException {
        if (staffId == null) {
            return null;
        }
        String sql = "SELECT * FROM bank_tellers WHERE UPPER(staff_id) = UPPER(?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, staffId.trim());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return makeTeller(rs);
            }
            return null;
        }
    }

    @Override
    public List<BankTeller> findAll() throws SQLException {
        List<BankTeller> tellers = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM bank_tellers ORDER BY staff_id")) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                tellers.add(makeTeller(rs));
            }
        }
        return tellers;
    }

    @Override
    public void update(BankTeller teller) throws SQLException {
        String sql = "UPDATE bank_tellers SET full_name = ?, password_hash = ? WHERE staff_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, teller.getFullName());
            ps.setString(2, teller.getPasswordHash());
            ps.setString(3, teller.getStaffId());
            ps.executeUpdate();
        }
    }

    @Override
    public boolean delete(String staffId) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM bank_tellers WHERE staff_id = ?")) {
            ps.setString(1, staffId);
            return ps.executeUpdate() > 0;
        }
    }

    /** Turns one database row into a BankTeller object. */
    private BankTeller makeTeller(ResultSet rs) throws SQLException {
        return new BankTeller(rs.getString("staff_id"), rs.getString("full_name"), rs.getString("password_hash"));
    }
}

