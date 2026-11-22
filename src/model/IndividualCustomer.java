package model;

import java.time.LocalDate;
import java.time.Period;
import java.util.Objects;

/** A person who banks with us. */
public class IndividualCustomer extends Customer {
    private final String idNumber;
    private String firstName;
    private String lastName;
    private final LocalDate dateOfBirth;
    private String address;
    private String nextOfKin;

    public IndividualCustomer(String customerId, String idNumber, String firstName, String lastName,
                              LocalDate dateOfBirth, String address, String nextOfKin,
                              String contactInfo, LocalDate dateJoined) {
        super(customerId, contactInfo, dateJoined);
        this.idNumber = requireText(idNumber, "ID number");
        this.firstName = requireText(firstName, "First name");
        this.lastName = requireText(lastName, "Last name");
        this.dateOfBirth = Objects.requireNonNull(dateOfBirth, "Date of birth is required.");
        this.address = requireText(address, "Address");
        this.nextOfKin = nextOfKin == null ? "" : nextOfKin.trim();
    }

    @Override
    public String getDetails() {
        return "Individual Customer " + getCustomerId() + "\n"
                + "Name: " + getDisplayName() + "\n"
                + "ID number: " + idNumber + "\n"
                + "Date of birth: " + dateOfBirth + " (age " + getAge() + ")\n"
                + "Address: " + address + "\n"
                + "Next of kin: " + (nextOfKin.isEmpty() ? "-" : nextOfKin) + "\n"
                + "Contact: " + getContactInfo() + "\n"
                + "Accounts held: " + getAccounts().size();
    }

    @Override
    public String getDisplayName() {
        return firstName + " " + lastName;
    }

    @Override
    public CustomerType getCustomerType() {
        return CustomerType.INDIVIDUAL;
    }

    /** OVERRIDES Customer.getAge(): a person's age comes from their date of birth. */
    @Override
    public int getAge() {
        return Period.between(dateOfBirth, LocalDate.now()).getYears();
    }

    public String getIdNumber() {
        return idNumber;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = requireText(firstName, "First name");
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = requireText(lastName, "Last name");
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = requireText(address, "Address");
    }

    public String getNextOfKin() {
        return nextOfKin;
    }

    public void setNextOfKin(String nextOfKin) {
        this.nextOfKin = nextOfKin == null ? "" : nextOfKin.trim();
    }
}

