package model;

import java.time.LocalDate;

/** A registered company or organisation that banks with us. */
public class CompanyCustomer extends Customer {
    private final String registrationNumber;
    private String companyName;
    private String lineOfBusiness;
    private double turnover;
    private String shareholderInfo;

    public CompanyCustomer(String customerId, String registrationNumber, String companyName,
                           String lineOfBusiness, double turnover, String shareholderInfo,
                           String contactInfo, LocalDate dateJoined) {
        super(customerId, contactInfo, dateJoined);
        this.registrationNumber = requireText(registrationNumber, "Registration number");
        this.companyName = requireText(companyName, "Company name");
        this.lineOfBusiness = requireText(lineOfBusiness, "Line of business");
        setTurnover(turnover);
        this.shareholderInfo = shareholderInfo == null ? "" : shareholderInfo.trim();
    }

    @Override
    public String getDetails() {
        return "Company Customer " + getCustomerId() + "\n"
                + "Company: " + companyName + "\n"
                + "Registration number: " + registrationNumber + "\n"
                + "Line of business: " + lineOfBusiness + "\n"
                + "Annual turnover: " + Money.format(turnover) + "\n"
                + "Shareholders: " + (shareholderInfo.isEmpty() ? "-" : shareholderInfo) + "\n"
                + "Contact: " + getContactInfo() + "\n"
                + "Accounts held: " + getAccounts().size();
    }

    @Override
    public String getDisplayName() {
        return companyName;
    }

    @Override
    public CustomerType getCustomerType() {
        return CustomerType.COMPANY;
    }

    /**
     * OVERRIDES Customer.canOpen(): a Cheque account is a salary account for a
     * working person, so companies may only open Savings and Investment accounts.
     */
    @Override
    public boolean canOpen(AccountType type) {
        return type != AccountType.CHEQUE;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = requireText(companyName, "Company name");
    }

    public String getLineOfBusiness() {
        return lineOfBusiness;
    }

    public void setLineOfBusiness(String lineOfBusiness) {
        this.lineOfBusiness = requireText(lineOfBusiness, "Line of business");
    }

    public double getTurnover() {
        return turnover;
    }

    public void setTurnover(double turnover) {
        if (turnover < 0) {
            throw new IllegalArgumentException("Turnover cannot be negative.");
        }
        this.turnover = Money.round(turnover);
    }

    public String getShareholderInfo() {
        return shareholderInfo;
    }

    public void setShareholderInfo(String shareholderInfo) {
        this.shareholderInfo = shareholderInfo == null ? "" : shareholderInfo.trim();
    }
}

