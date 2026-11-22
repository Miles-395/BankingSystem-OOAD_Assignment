package model;

/**
 * Base class for every business-rule violation in the banking domain.
 * Checked, so callers (controllers) are forced to handle rule failures explicitly.
 */
public class BankingException extends Exception {
    public BankingException(String message) {
        super(message);
    }

    public BankingException(String message, Throwable cause) {
        super(message, cause);
    }
}

