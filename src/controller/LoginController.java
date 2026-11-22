package controller;

import model.AuthenticationException;
import model.BankTeller;
import model.ValidationException;

import java.sql.SQLException;

/** Handles the Login use case for LoginView. */
public class LoginController {
    private final AuthService authService = new AuthService();
    private final SessionManager session;

    public LoginController(SessionManager session) {
        this.session = session;
    }

    public BankTeller login(String staffId, String password)
            throws ValidationException, AuthenticationException, SQLException {
        String id = InputValidator.requireText(staffId, "Staff ID");
        if (password == null || password.isEmpty()) {
            throw new ValidationException("Password is required.");
        }
        BankTeller teller = authService.authenticate(id, password);
        session.login(teller);
        return teller;
    }

    public void logout() {
        session.logout();
    }

    public boolean isLoggedIn() {
        return session.isLoggedIn();
    }

    public BankTeller getCurrentTeller() {
        return session.getCurrentTeller();
    }
}

