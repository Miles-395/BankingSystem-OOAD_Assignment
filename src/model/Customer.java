package model;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public abstract class Customer {
    private final String customerId;
    private String contactInfo;
    private final LocalDate dateJoined;
    private final List<Account> accounts = new ArrayList<>();

    protected Customer(String customerId, String contactInfo, LocalDate dateJoined) {
        this.customerId = requireText(customerId, "Customer id");
        this.contactInfo = requireText(contactInfo, "Contact information");
        this.dateJoined = dateJoined == null ? LocalDate.now() : dateJoined;
    }

    /** @return a multi-line description of the customer; each subclass describes itself differently. */
    public abstract String getDetails();

    /** @return the name shown in lists and drop-downs. */
    public abstract String getDisplayName();

    public abstract CustomerType getCustomerType();

    public int getAge() {
        return Period.between(dateJoined, LocalDate.now()).getYears();
    }

    public boolean canOpen(AccountType type) {
        return true;
    }

    /** Adds an account to this customer. The account must already name this customer as owner. */
    public void addAccount(Account account) {
        Objects.requireNonNull(account, "account");
        if (account.getOwner() != this) {
            throw new IllegalArgumentException("Account " + account.getAccountNumber()
                    + " belongs to a different customer.");
        }
        if (!accounts.contains(account)) {
            accounts.add(account);
        }
    }

    /** @return a read-only view of the accounts */
    public List<Account> getAccounts() {
        return Collections.unmodifiableList(accounts);
    }

    public double getTotalBalance() {
        double total = 0;
        for (Account account : accounts) {
            total += account.getBalance();
        }
        return Money.round(total);
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getContactInfo() {
        return contactInfo;
    }

    public void setContactInfo(String contactInfo) {
        this.contactInfo = requireText(contactInfo, "Contact information");
    }

    public LocalDate getDateJoined() {
        return dateJoined;
    }

    protected static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required.");
        }
        return value.trim();
    }

    @Override
    public String toString() {
        return getDisplayName() + " (" + customerId + ")";
    }
}

