package model;

/** Thrown when an amount is zero, negative or otherwise not acceptable. */
public class InvalidAmountException extends BankingException {
    public InvalidAmountException(String message) {
        super(message);
    }
}

