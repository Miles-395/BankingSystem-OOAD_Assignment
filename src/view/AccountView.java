package view;

import model.Account;
import model.AccountType;
import model.Customer;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/** Code for AccountView.fxml: lists all accounts, opens new ones and closes existing ones. */
public class AccountView extends BaseView {
    // "All Accounts" tab
    @FXML
    private TableView<Account> accountTable;
    @FXML
    private Label featuresLabel;

    // "Open Account" tab
    @FXML
    private ComboBox<Customer> customerBox;
    @FXML
    private ComboBox<AccountType> typeBox;
    @FXML
    private ComboBox<String> branchBox;
    @FXML
    private TextField depositField;
    @FXML
    private Label employerLabel;
    @FXML
    private TextField employerField;
    @FXML
    private Label employerAddressLabel;
    @FXML
    private TextField employerAddressField;
    @FXML
    private Label rulesLabel;

    @Override
    protected void start() {
        setUpColumns(accountTable);
        // getFeatures() is polymorphic: every account type describes its own rules.
        accountTable.getSelectionModel().selectedItemProperty().addListener(new ChangeListener<Account>() {
            @Override
            public void changed(ObservableValue<? extends Account> obs, Account oldValue, Account a) {
                if (a == null) {
                    featuresLabel.setText("Select an account to see its rules.");
                } else {
                    featuresLabel.setText(a + ": " + a.getFeatures());
                }
            }
        });
        refresh();

        typeBox.getItems().setAll(AccountType.values());
        try {
            customerBox.getItems().setAll(context.getCustomerController().getAllCustomers());
        } catch (Exception e) {
            showError(e.getMessage());
        }
        handleTypeChanged();
    }

    /** The text shown in each table cell. The row is always an Account here. */
    @Override
    protected String cellText(Object row, String column) {
        Account a = (Account) row;
        if (column.equals("Account no.")) {
            return a.getAccountNumber();
        } else if (column.equals("Type")) {
            return a.getAccountType().getLabel();
        } else if (column.equals("Customer")) {
            return a.getOwner().getDisplayName();
        } else if (column.equals("Branch")) {
            return a.getBranchName();
        } else if (column.equals("Balance")) {
            return Formats.money(a.getBalance());
        } else if (column.equals("Status")) {
            return a.getStatus().getLabel();
        } else if (column.equals("Opened")) {
            return Formats.date(a.getDateOpened());
        } else {
            return "";
        }
    }

    @FXML
    private void refresh() {
        try {
            accountTable.getItems().setAll(context.getAccountController().getAllAccounts());
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void closeAccount() {
        Account selected = accountTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Please select an account first.");
            return;
        }
        try {
            if (confirm("Close account " + selected.getAccountNumber() + "?",
                    "A closed account cannot accept any more transactions.")) {
                String message = context.getAccountController().closeAccount(selected.getAccountNumber());
                showInfo("Account closed", message);
                refresh();
            }
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    /**
     * Runs when a different account type is chosen. Shows the employment fields only
     * for Cheque accounts, and the rules of the chosen type.
     */
    @FXML
    private void handleTypeChanged() {
        AccountType t = typeBox.getValue();
        boolean cheque = (t == AccountType.CHEQUE);
        Node[] employerFields = {employerLabel, employerField, employerAddressLabel, employerAddressField};
        for (Node node : employerFields) {
            node.setVisible(cheque);
            node.setManaged(cheque);
        }
        if (t == AccountType.SAVINGS) {
            rulesLabel.setText("Savings: deposits only, no withdrawals. Earns 0.05% interest per month.");
        } else if (t == AccountType.INVESTMENT) {
            rulesLabel.setText("Investment: needs an initial deposit of at least BWP 500.00. Earns 5% per month.");
        } else if (t == AccountType.CHEQUE) {
            rulesLabel.setText("Cheque: salary account for working individuals. Employer details are required.");
        } else {
            rulesLabel.setText("");
        }
    }

    @FXML
    private void openAccount() {
        try {
            Customer c = customerBox.getValue();
            String customerId = null;
            if (c != null) {
                customerId = c.getCustomerId();
            }
            Account account = context.getAccountController().openAccount(customerId, typeBox.getValue(),
                    branchBox.getEditor().getText(), depositField.getText(), employerField.getText(),
                    employerAddressField.getText());
            showInfo("Account opened", account.getAccountType().getLabel() + " account "
                    + account.getAccountNumber() + " opened for " + c.getDisplayName() + ". Status: "
                    + account.getStatus().getLabel() + ", balance " + Formats.money(account.getBalance()) + ".");
            depositField.clear();
            employerField.clear();
            employerAddressField.clear();
            refresh();
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }
}

