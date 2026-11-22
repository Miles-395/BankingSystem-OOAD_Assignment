package model;

/** Thrown when an operation is not valid for the account's current lifecycle state. */
public class AccountStateException extends BankingException {
    public AccountStateException(String message) {
        super(message);
    }
}
