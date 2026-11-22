package view;

import model.Account;
import model.Transaction;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.List;

/** Code for TransactionView.fxml: deposits, withdrawals, transfers and the transaction history. */
public class TransactionView extends BaseView {
    @FXML
    private ComboBox<Account> accountBox;
    @FXML
    private Label accountInfoLabel;
    @FXML
    private TextField depositAmountField;
    @FXML
    private TextField withdrawAmountField;
    @FXML
    private ComboBox<Account> targetBox;
    @FXML
    private TextField transferAmountField;
    @FXML
    private TableView<Transaction> historyTable;

    @Override
    protected void start() {
        setUpColumns(historyTable);
        loadAccounts(null);
    }

    /** The text shown in each cell of the history table. The row is always a Transaction here. */
    @Override
    protected String cellText(Object row, String column) {
        Transaction t = (Transaction) row;
        if (column.equals("Date")) {
            return Formats.dateTime(t.getDate());
        } else if (column.equals("Type")) {
            return t.getType().getLabel();
        } else if (column.equals("Amount")) {
            return Formats.money(t.getSignedAmount());
        } else if (column.equals("Balance after")) {
            return Formats.money(t.getBalanceAfter());
        } else if (column.equals("Description")) {
            return t.getDescription();
        } else if (column.equals("Transaction ID")) {
            return t.getTransactionId();
        } else {
            return "";
        }
    }

    /** Runs when a different account is chosen: shows its details and history. */
    @FXML
    private void handleAccountChanged() {
        showAccount(accountBox.getValue());
    }

    @FXML
    private void deposit() {
        try {
            // 1: selectAccount and enterAmount, then 1.1 initiateDeposit(accountNumber, amount)
            String result = context.getTransactionController().initiateDeposit(selectedNumber(),
                    depositAmountField.getText());
            depositAmountField.clear();
            done("Deposit successful", result);
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void withdraw() {
        try {
            String result = context.getTransactionController().withdraw(selectedNumber(),
                    withdrawAmountField.getText());
            withdrawAmountField.clear();
            done("Withdrawal successful", result);
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void transfer() {
        try {
            String targetNumber = null;
            if (targetBox.getValue() != null) {
                targetNumber = targetBox.getValue().getAccountNumber();
            }
            String result = context.getTransactionController().transfer(selectedNumber(), targetNumber,
                    transferAmountField.getText());
            transferAmountField.clear();
            done("Transfer successful", result);
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    private String selectedNumber() {
        Account a = accountBox.getValue();
        if (a == null) {
            return null;
        } else {
            return a.getAccountNumber();
        }
    }

    private void done(String header, String message) {
        showInfo(header, message);
        loadAccounts(selectedNumber());
    }

    /** Reloads accounts from the database and keeps the current selection. */
    private void loadAccounts(String keepSelected) {
        try {
            List<Account> open = context.getAccountController().getOpenAccounts();
            accountBox.getItems().setAll(open);
            targetBox.getItems().setAll(open);
            // Select the same account again after reloading
            for (Account a : open) {
                if (a.getAccountNumber().equals(keepSelected)) {
                    accountBox.setValue(a);
                }
            }
            showAccount(accountBox.getValue());
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    private void showAccount(Account a) {
        if (a == null) {
            accountInfoLabel.setText("");
            historyTable.getItems().clear();
            return;
        }
        accountInfoLabel.setText(a.getOwner().getDisplayName() + "  |  " + a.getAccountType().getLabel()
                + "  |  Balance " + Formats.money(a.getBalance()) + "  |  " + a.getStatus().getLabel() + "\n"
                + a.getFeatures());
        try {
            historyTable.getItems().setAll(context.getTransactionController().getHistory(a.getAccountNumber()));
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }
}

