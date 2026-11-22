package model;

/** Thrown when a withdrawal or transfer exceeds the available balance. */
public class InsufficientFundsException extends BankingException {
    private final double available;
    private final double requested;

    public InsufficientFundsException(double available, double requested) {
        super(String.format("Insufficient funds: requested BWP %,.2f but only BWP %,.2f is available.",
                requested, available));
        this.available = available;
        this.requested = requested;
    }

    public double getAvailable() {
        return available;
    }

    public double getRequested() {
        return requested;
    }
}

