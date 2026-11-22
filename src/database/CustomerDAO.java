package database;

import model.Account;
import model.CompanyCustomer;
import model.Customer;
import model.IndividualCustomer;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Saves and loads customers using JDBC.
 * Like the class diagram, the shared details go in the "customers" table and the extra
 * details go in "individual_customers" or "company_customers".
 * When a customer is loaded, all of their accounts are loaded too.
 */
public class CustomerDAO implements DataAccessObject<Customer> {

    // One query that joins the three customer tables together
    private static final String SELECT_CUSTOMERS =
            "SELECT * FROM customers c "
                    + "LEFT JOIN individual_customers i ON i.customer_id = c.customer_id "
                    + "LEFT JOIN company_customers co ON co.customer_id = c.customer_id ";

    // ------------------------------------------------------------ Create

    @Override
    public void save(Customer customer) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO customers (customer_id, customer_type, contact_info, date_joined) VALUES (?, ?, ?, ?)");
            ps.setString(1, customer.getCustomerId());
            ps.setString(2, customer.getCustomerType().name());
            ps.setString(3, customer.getContactInfo());
            ps.setDate(4, Date.valueOf(customer.getDateJoined()));
            ps.executeUpdate();

            // Write the extra details depending on what kind of customer it is
            if (customer instanceof IndividualCustomer) {
                IndividualCustomer person = (IndividualCustomer) customer;
                ps = conn.prepareStatement("INSERT INTO individual_customers (customer_id, id_number, first_name, "
                        + "last_name, date_of_birth, address, next_of_kin) VALUES (?, ?, ?, ?, ?, ?, ?)");
                ps.setString(1, person.getCustomerId());
                ps.setString(2, person.getIdNumber());
                ps.setString(3, person.getFirstName());
                ps.setString(4, person.getLastName());
                ps.setDate(5, Date.valueOf(person.getDateOfBirth()));
                ps.setString(6, person.getAddress());
                ps.setString(7, person.getNextOfKin());
                ps.executeUpdate();
            } else {
                CompanyCustomer company = (CompanyCustomer) customer;
                ps = conn.prepareStatement("INSERT INTO company_customers (customer_id, registration_number, "
                        + "company_name, line_of_business, turnover, shareholder_info) VALUES (?, ?, ?, ?, ?, ?)");
                ps.setString(1, company.getCustomerId());
                ps.setString(2, company.getRegistrationNumber());
                ps.setString(3, company.getCompanyName());
                ps.setString(4, company.getLineOfBusiness());
                ps.setDouble(5, company.getTurnover());
                ps.setString(6, company.getShareholderInfo());
                ps.executeUpdate();
            }
        }
    }

    // ------------------------------------------------------------ Read

    @Override
    public Customer findById(String customerId) throws SQLException {
        List<Customer> found = runQuery(SELECT_CUSTOMERS + "WHERE c.customer_id = ?", customerId);
        return found.isEmpty() ? null : found.get(0);
    }

    @Override
    public List<Customer> findAll() throws SQLException {
        return runQuery(SELECT_CUSTOMERS + "ORDER BY c.customer_id", null);
    }

    /** Finds customers whose id, name, ID number or registration number contains the text. */
    public List<Customer> search(String text) throws SQLException {
        String like = "%" + text.trim().toLowerCase() + "%";
        String sql = SELECT_CUSTOMERS
                + "WHERE LOWER(c.customer_id) LIKE ? OR LOWER(i.first_name) LIKE ? OR LOWER(i.last_name) LIKE ? "
                + "OR LOWER(co.company_name) LIKE ? OR LOWER(i.id_number) LIKE ? "
                + "OR LOWER(co.registration_number) LIKE ? ORDER BY c.customer_id";
        List<Customer> customers = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 1; i <= 6; i++) {
                ps.setString(i, like);
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                customers.add(makeCustomer(rs));
            }
            for (Customer c : customers) {
                loadAccounts(conn, c);
            }
        }
        return customers;
    }

    public boolean idNumberExists(String idNumber) throws SQLException {
        return exists("SELECT 1 FROM individual_customers WHERE LOWER(id_number) = LOWER(?)", idNumber.trim());
    }

    public boolean registrationNumberExists(String registrationNumber) throws SQLException {
        return exists("SELECT 1 FROM company_customers WHERE LOWER(registration_number) = LOWER(?)",
                registrationNumber.trim());
    }

    /** Number of customers in the database. */
    public int count() throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM customers")) {
            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1);
        }
    }

    /** Makes the next customer id, e.g. C0011 when the highest id is C0010. */
    public String nextCustomerId() throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT MAX(customer_id) FROM customers")) {
            ResultSet rs = ps.executeQuery();
            int next = 1;
            if (rs.next() && rs.getString(1) != null) {
                next = Integer.parseInt(rs.getString(1).substring(1)) + 1; // remove the "C" and add 1
            }
            return String.format("C%04d", next);
        }
    }

    // ------------------------------------------------------------ Update

    @Override
    public void update(Customer customer) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement("UPDATE customers SET contact_info = ? WHERE customer_id = ?");
            ps.setString(1, customer.getContactInfo());
            ps.setString(2, customer.getCustomerId());
            ps.executeUpdate();

            if (customer instanceof IndividualCustomer) {
                IndividualCustomer person = (IndividualCustomer) customer;
                ps = conn.prepareStatement("UPDATE individual_customers SET first_name = ?, last_name = ?, "
                        + "address = ?, next_of_kin = ? WHERE customer_id = ?");
                ps.setString(1, person.getFirstName());
                ps.setString(2, person.getLastName());
                ps.setString(3, person.getAddress());
                ps.setString(4, person.getNextOfKin());
                ps.setString(5, person.getCustomerId());
                ps.executeUpdate();
            } else {
                CompanyCustomer company = (CompanyCustomer) customer;
                ps = conn.prepareStatement("UPDATE company_customers SET company_name = ?, line_of_business = ?, "
                        + "turnover = ?, shareholder_info = ? WHERE customer_id = ?");
                ps.setString(1, company.getCompanyName());
                ps.setString(2, company.getLineOfBusiness());
                ps.setDouble(3, company.getTurnover());
                ps.setString(4, company.getShareholderInfo());
                ps.setString(5, company.getCustomerId());
                ps.executeUpdate();
            }
        }
    }

    // ------------------------------------------------------------ Delete

    /** Deletes a customer. Their accounts and transactions are deleted too (ON DELETE CASCADE). */
    @Override
    public boolean delete(String customerId) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM customers WHERE customer_id = ?")) {
            ps.setString(1, customerId);
            return ps.executeUpdate() > 0;
        }
    }

    // ------------------------------------------------------------ helpers

    /** Runs a customer query (with at most one ? parameter) and loads each customer's accounts. */
    private List<Customer> runQuery(String sql, String parameter) throws SQLException {
        List<Customer> customers = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (parameter != null) {
                ps.setString(1, parameter);
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                customers.add(makeCustomer(rs));
            }
            for (Customer c : customers) {
                loadAccounts(conn, c);
            }
        }
        return customers;
    }

    /** Turns one row into an IndividualCustomer or a CompanyCustomer. */
    private Customer makeCustomer(ResultSet rs) throws SQLException {
        String id = rs.getString("customer_id");
        String contact = rs.getString("contact_info");
        if (rs.getString("customer_type").equals("INDIVIDUAL")) {
            return new IndividualCustomer(id, rs.getString("id_number"), rs.getString("first_name"),
                    rs.getString("last_name"), rs.getDate("date_of_birth").toLocalDate(), rs.getString("address"),
                    rs.getString("next_of_kin"), contact, rs.getDate("date_joined").toLocalDate());
        }
        return new CompanyCustomer(id, rs.getString("registration_number"), rs.getString("company_name"),
                rs.getString("line_of_business"), rs.getDouble("turnover"), rs.getString("shareholder_info"),
                contact, rs.getDate("date_joined").toLocalDate());
    }

    /** Loads the customer's accounts and adds them to the customer. */
    private void loadAccounts(Connection conn, Customer customer) throws SQLException {
        PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM accounts WHERE customer_id = ? ORDER BY account_number");
        ps.setString(1, customer.getCustomerId());
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            Account account = AccountDAO.makeAccount(rs, customer);
            customer.addAccount(account);
        }
    }

    private boolean exists(String sql, String value) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, value);
            return ps.executeQuery().next();
        }
    }
}

