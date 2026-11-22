package model;

/** Kinds of movement recorded against an account. */
public enum TransactionType {
    DEPOSIT("Deposit", true),
    WITHDRAWAL("Withdrawal", false),
    INTEREST("Interest", true),
    TRANSFER_IN("Transfer In", true),
    TRANSFER_OUT("Transfer Out", false);

    private final String label;
    private final boolean credit;

    TransactionType(String label, boolean credit) {
        this.label = label;
        this.credit = credit;
    }

    public String getLabel() {
        return label;
    }

    /** @return true if this type increases the balance. */
    public boolean isCredit() {
        return credit;
    }

    @Override
    public String toString() {
        return label;
    }
}

