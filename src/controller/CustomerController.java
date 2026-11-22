package controller;

import database.CustomerDAO;
import model.CompanyCustomer;
import model.Customer;
import model.IndividualCustomer;
import model.ValidationException;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.Period;
import java.util.List;

/** Registers and finds customers for CustomerView. */
public class CustomerController {
    public static final int MINIMUM_AGE = 18;

    private final CustomerDAO customerDAO = new CustomerDAO();

    public IndividualCustomer registerIndividual(String idNumber, String firstName, String lastName,
                                                 LocalDate dateOfBirth, String address, String nextOfKin,
                                                 String contactInfo) throws ValidationException, SQLException {
        // 1. Check the input
        String id = InputValidator.requireText(idNumber, "ID number");
        InputValidator.requireText(firstName, "First name");
        InputValidator.requireText(lastName, "Last name");
        InputValidator.requireText(address, "Address");
        InputValidator.requireText(contactInfo, "Contact information");
        if (dateOfBirth == null) {
            throw new ValidationException("Date of birth is required.");
        }
        if (Period.between(dateOfBirth, LocalDate.now()).getYears() < MINIMUM_AGE) {
            throw new ValidationException("Customer must be at least " + MINIMUM_AGE + " years old.");
        }
        if (customerDAO.idNumberExists(id)) {
            throw new ValidationException("A customer with ID number " + id + " already exists.");
        }
        // 2. Create the object and 3. save it
        IndividualCustomer customer = new IndividualCustomer(customerDAO.nextCustomerId(), id, firstName,
                lastName, dateOfBirth, address, nextOfKin, contactInfo, LocalDate.now());
        customerDAO.save(customer);
        return customer;
    }

    public CompanyCustomer registerCompany(String registrationNumber, String companyName, String lineOfBusiness,
                                           String turnoverText, String shareholderInfo, String contactInfo)
            throws ValidationException, SQLException {
        String reg = InputValidator.requireText(registrationNumber, "Registration number");
        InputValidator.requireText(companyName, "Company name");
        InputValidator.requireText(lineOfBusiness, "Line of business");
        InputValidator.requireText(contactInfo, "Contact information");
        double turnover = InputValidator.parseNonNegative(turnoverText, "Turnover");
        if (customerDAO.registrationNumberExists(reg)) {
            throw new ValidationException("A company with registration number " + reg + " already exists.");
        }
        CompanyCustomer customer = new CompanyCustomer(customerDAO.nextCustomerId(), reg, companyName,
                lineOfBusiness, turnover, shareholderInfo, contactInfo, LocalDate.now());
        customerDAO.save(customer);
        return customer;
    }

    public List<Customer> getAllCustomers() throws SQLException {
        return customerDAO.findAll();
    }

    /** Searches customers; an empty search box shows everyone. */
    public List<Customer> search(String text) throws SQLException {
        if (text == null || text.isBlank()) {
            return getAllCustomers();
        }
        return customerDAO.search(text);
    }
}

