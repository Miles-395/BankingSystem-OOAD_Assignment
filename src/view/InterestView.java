package view;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import model.Account;
import model.Interest;

import java.time.YearMonth;
import java.util.List;

/** Code for InterestView.fxml: previews and pays monthly interest on Savings and Investment accounts. */
public class InterestView extends BaseView {
    @FXML
    private ComboBox<YearMonth> monthBox;
    @FXML
    private Label statusLabel;
    @FXML
    private TableView<Account> interestTable;
    @FXML
    private Label totalLabel;

    @Override
    protected void start() {
        setUpColumns(interestTable);
        // The last 12 months to choose from
        YearMonth now = YearMonth.now();
        for (int i = 0; i < 12; i++) {
            monthBox.getItems().add(now.minusMonths(i));
        }
        monthBox.setValue(now);
        refresh();
    }

    /** The text shown in each table cell. The row is an Account that implements Interest. */
    @Override
    protected String cellText(Object row, String column) {
        Account a = (Account) row;
        Interest interest = (Interest) row;
        if (column.equals("Account no.")) {
            return a.getAccountNumber();
        } else if (column.equals("Customer")) {
            return a.getOwner().getDisplayName();
        } else if (column.equals("Type")) {
            return a.getAccountType().getLabel();
        } else if (column.equals("Balance")) {
            return Formats.money(a.getBalance());
        } else if (column.equals("Monthly rate")) {
            return Formats.percent(interest.getInterestRate());
        } else if (column.equals("Interest due")) {
            return Formats.money(interest.calculateInterest());
        } else {
            return "";
        }
    }

    /** Asks the teller to confirm, then pays interest for the chosen month. */
    @FXML
    private void payInterest() {
        try {
            if (confirm("Pay interest for " + monthBox.getValue() + "?", "Interest will be added to every active "
                    + "Savings and Investment account. This can only be done once per month.")) {
                String message = context.getInterestController().payMonthlyInterest(monthBox.getValue());
                showInfo("Interest paid", message);
                refresh();
            }
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    /** Reloads the table, the total and the "paid / not paid" label. Also runs when the month changes. */
    @FXML
    private void refresh() {
        try {
            List<Account> accounts = context.getInterestController().getInterestAccounts();
            interestTable.getItems().setAll(accounts);
            double sum = 0;
            for (Account a : accounts) {
                sum += ((Interest) a).calculateInterest();
            }
            totalLabel.setText("Total interest due: " + Formats.money(sum));

            boolean paid = context.getInterestController().isPaid(monthBox.getValue());
            statusLabel.getStyleClass().removeAll("paid", "unpaid");
            if (paid) {
                statusLabel.setText("Already paid");
                statusLabel.getStyleClass().add("paid");
            } else {
                statusLabel.setText("Not yet paid");
                statusLabel.getStyleClass().add("unpaid");
            }
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }
}

