package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.UUID;

/**
 * An immutable record of money moving into or out of an account.
 * Composed by Account: a transaction cannot exist without the account it belongs to.
 */
public class Transaction {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");

    private final String transactionId;
    private final String accountNumber;
    private final LocalDateTime date;
    private final double amount;
    private final TransactionType type;
    private final double balanceAfter;
    private final String description;

    /** Creates a brand-new transaction with a generated id and the current time. */
    public Transaction(String accountNumber, TransactionType type, double amount,
                       double balanceAfter, String description) {
        this(generateId(), accountNumber, LocalDateTime.now(), type, amount, balanceAfter, description);
    }

    /** Re-creates a transaction loaded from the database (overloaded constructor). */
    public Transaction(String transactionId, String accountNumber, LocalDateTime date, TransactionType type,
                       double amount, double balanceAfter, String description) {
        this.transactionId = Objects.requireNonNull(transactionId, "transactionId");
        this.accountNumber = Objects.requireNonNull(accountNumber, "accountNumber");
        this.date = Objects.requireNonNull(date, "date");
        this.type = Objects.requireNonNull(type, "type");
        this.amount = Money.round(amount);
        this.balanceAfter = Money.round(balanceAfter);
        this.description = description == null ? "" : description;
    }

    private static String generateId() {
        return "TXN-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public double getAmount() {
        return amount;
    }

    public TransactionType getType() {
        return type;
    }

    public double getBalanceAfter() {
        return balanceAfter;
    }

    public String getDescription() {
        return description;
    }

    /** @return the amount with its sign: negative for debits. */
    public double getSignedAmount() {
        return type.isCredit() ? amount : -amount;
    }

    public String getTransactionDetails() {
        return String.format("%s | %s | %s | %s | %s | balance %s",
                transactionId, date.format(FORMAT), accountNumber, type.getLabel(),
                Money.format(amount), Money.format(balanceAfter));
    }

    @Override
    public String toString() {
        return getTransactionDetails();
    }
}

