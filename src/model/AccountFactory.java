package model;

/**
 * Factory that creates the right Account subclass for an AccountType.
 * Callers work with the abstract Account type and never need "new SavingsAccount(...)".
 */
public final class AccountFactory {
    private AccountFactory() {
    }

    public static Account create(AccountType type, String accountNumber, Customer owner, String branchName,
                                 String employerName, String employerAddress) {
        if (type == AccountType.SAVINGS) {
            return new SavingsAccount(accountNumber, owner, branchName);
        } else if (type == AccountType.INVESTMENT) {
            return new InvestmentAccount(accountNumber, owner, branchName);
        } else if (type == AccountType.CHEQUE) {
            return new ChequeAccount(accountNumber, owner, branchName, employerName, employerAddress);
        } else {
            throw new IllegalArgumentException("Unknown account type: " + type);
        }
    }

    /** OVERLOADED: convenience version for account types that need no employer details. */
    public static Account create(AccountType type, String accountNumber, Customer owner, String branchName) {
        return create(type, accountNumber, owner, branchName, null, null);
    }
}

