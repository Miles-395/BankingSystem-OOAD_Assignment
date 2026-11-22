package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Gives out connections to the H2 database.
 * The database is saved in a file called "bankingdb" inside the "data" folder.
 */
public class DatabaseConnection {
    private static String url = "jdbc:h2:./data/bankingdb";
    private static final String USER = "sa";
    private static final String PASSWORD = "";

    /** Lets the tests use a separate, temporary database. */
    public static void setUrl(String newUrl) {
        url = newUrl;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, USER, PASSWORD);
    }
}

