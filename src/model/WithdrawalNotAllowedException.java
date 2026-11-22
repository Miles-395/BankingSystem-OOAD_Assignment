package model;

/** Thrown when a withdrawal is attempted on an account type that forbids it (e.g. Savings). */
public class WithdrawalNotAllowedException extends BankingException {
    public WithdrawalNotAllowedException(String message) {
        super(message);
    }
}

