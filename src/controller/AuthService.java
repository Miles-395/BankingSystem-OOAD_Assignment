package controller;

import database.BankTellerDAO;
import model.AuthenticationException;
import model.BankTeller;

import java.sql.SQLException;

/**
 * Follows the Login sequence diagram:
 * authenticate(staffId, password), then queryUserCredentials(staffId), then validatePassword.
 */
public class AuthService {
    private final BankTellerDAO tellerDAO = new BankTellerDAO();

    public BankTeller authenticate(String staffId, String password) throws AuthenticationException, SQLException {
        BankTeller teller = tellerDAO.queryUserCredentials(staffId);
        if (teller == null || !PasswordHasher.matches(password, teller.getPasswordHash())) {
            // Same message for both cases, so nobody can guess which staff ids exist
            throw new AuthenticationException("Invalid staff ID or password.");
        }
        return teller;
    }
}

