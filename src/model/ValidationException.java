package model;

/** Thrown by controllers when user input from a view fails validation. */
public class ValidationException extends BankingException {
    public ValidationException(String message) {
        super(message);
    }
}
