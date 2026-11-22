package view;

import model.Account;
import model.Customer;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.time.LocalDate;

/** Code for CustomerView.fxml: lists customers and registers individual or company customers. */
public class CustomerView extends BaseView {
    // "All Customers" tab
    @FXML
    private TextField searchField;
    @FXML
    private TableView<Customer> customerTable;
    @FXML
    private TextArea detailsArea;

    // "Register Individual" tab
    @FXML
    private TextField idNumberField;
    @FXML
    private TextField firstNameField;
    @FXML
    private TextField lastNameField;
    @FXML
    private DatePicker dobPicker;
    @FXML
    private TextField addressField;
    @FXML
    private TextField nextOfKinField;
    @FXML
    private TextField contactField;

    // "Register Company" tab
    @FXML
    private TextField regNoField;
    @FXML
    private TextField companyNameField;
    @FXML
    private TextField businessField;
    @FXML
    private TextField turnoverField;
    @FXML
    private TextField shareholdersField;
    @FXML
    private TextField companyContactField;

    @Override
    protected void start() {
        setUpColumns(customerTable);
        // getDetails() is polymorphic: individuals and companies describe themselves differently.
        customerTable.getSelectionModel().selectedItemProperty().addListener(new ChangeListener<Customer>() {
            @Override
            public void changed(ObservableValue<? extends Customer> obs, Customer oldValue, Customer c) {
                if (c == null) {
                    detailsArea.setText("");
                } else {
                    detailsArea.setText(c.getDetails() + "\n\nAccounts:\n" + accountsText(c));
                }
            }
        });
        refresh();
    }

    /** The text shown in each table cell. The row is always a Customer here. */
    @Override
    protected String cellText(Object row, String column) {
        Customer c = (Customer) row;
        if (column.equals("Customer ID")) {
            return c.getCustomerId();
        } else if (column.equals("Name")) {
            return c.getDisplayName();
        } else if (column.equals("Type")) {
            return c.getCustomerType().getLabel();
        } else if (column.equals("Contact")) {
            return c.getContactInfo();
        } else if (column.equals("Accounts")) {
            return String.valueOf(c.getAccounts().size());
        } else if (column.equals("Total balance")) {
            return Formats.money(c.getTotalBalance());
        } else {
            return "";
        }
    }

    /** One line of text for each of the customer's accounts. */
    private String accountsText(Customer c) {
        if (c.getAccounts().isEmpty()) {
            return "  (none yet)";
        }
        String text = "";
        for (Account a : c.getAccounts()) {
            text += "  " + a.getAccountNumber() + "  " + a.getAccountType().getLabel() + "  "
                    + Formats.money(a.getBalance()) + "  " + a.getStatus().getLabel() + "\n";
        }
        return text;
    }

    /** Runs every time a key is typed in the search box (onKeyReleased in the FXML). */
    @FXML
    private void handleSearch() {
        refresh();
    }

    private void refresh() {
        try {
            customerTable.getItems().setAll(context.getCustomerController().search(searchField.getText()));
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void registerIndividual() {
        try {
            LocalDate date = dobPicker.getValue();
            Customer c = context.getCustomerController().registerIndividual(idNumberField.getText(),
                    firstNameField.getText(), lastNameField.getText(), date, addressField.getText(),
                    nextOfKinField.getText(), contactField.getText());
            showInfo("Customer registered", c.getDisplayName() + " was registered as " + c.getCustomerId()
                    + ".\nYou can now open accounts for them on the Accounts screen.");
            idNumberField.clear();
            firstNameField.clear();
            lastNameField.clear();
            dobPicker.setValue(null);
            addressField.clear();
            nextOfKinField.clear();
            contactField.clear();
            refresh();
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void registerCompany() {
        try {
            Customer c = context.getCustomerController().registerCompany(regNoField.getText(),
                    companyNameField.getText(), businessField.getText(), turnoverField.getText(),
                    shareholdersField.getText(), companyContactField.getText());
            showInfo("Company registered", c.getDisplayName() + " was registered as " + c.getCustomerId() + ".");
            regNoField.clear();
            companyNameField.clear();
            businessField.clear();
            turnoverField.clear();
            shareholdersField.clear();
            companyContactField.clear();
            refresh();
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }
}

