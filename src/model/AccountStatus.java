package model;

/**
 * Lifecycle states of an account
 * Account created, then PENDING_ACTIVATION, then ACTIVE (after the minimum deposit),
 */
public enum AccountStatus {
    PENDING_ACTIVATION("Pending Activation"),
    ACTIVE("Active"),
    CLOSED("Closed");

    private final String label;

    AccountStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}


