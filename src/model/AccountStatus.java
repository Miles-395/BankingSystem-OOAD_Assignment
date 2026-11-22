package model;

/**
 * Lifecycle states of an account, taken from the BS State Machine diagram:
 * Account created, then PENDING_ACTIVATION, then ACTIVE (after the minimum deposit), then CLOSED (when closed).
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


