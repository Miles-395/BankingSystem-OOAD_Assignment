package model;

/** Thrown when a bank teller cannot be authenticated. */
public class AuthenticationException extends BankingException {
    public AuthenticationException(String message) {
        super(message);
    }
}

