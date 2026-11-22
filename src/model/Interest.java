package model;

/**
 * The Interest interface from the class diagram.
 * Savings and Investment accounts implement it, so the bank can pay interest
 * to any account that "is an" Interest without knowing its exact type (polymorphism).
 */
public interface Interest {

    /** The monthly interest rate, e.g. 0.05 means 5%. */
    double getInterestRate();

    /** Works out this month's interest on the current balance. */
    double calculateInterest();

    /**
     * Adds this month's interest to the account.
     * Returns the interest transaction, or null if no interest was paid.
     */
    Transaction payInterest() throws BankingException;
}

