package view;

import controller.BankSummary;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

/** Code for OverviewView.fxml: the summary cards on the first screen after login. */
public class OverviewView extends BaseView {
    @FXML
    private Label customersLabel;
    @FXML
    private Label accountsLabel;
    @FXML
    private Label activeLabel;
    @FXML
    private Label pendingLabel;
    @FXML
    private Label depositsLabel;
    @FXML
    private Label typesLabel;

    @Override
    protected void start() {
        try {
            BankSummary s = context.getAccountController().getSummary();
            customersLabel.setText(String.valueOf(s.customers));
            accountsLabel.setText(String.valueOf(s.accounts));
            activeLabel.setText(String.valueOf(s.activeAccounts));
            pendingLabel.setText(String.valueOf(s.pendingAccounts));
            depositsLabel.setText(Formats.money(s.totalDeposits));
            typesLabel.setText(s.savingsAccounts + " / " + s.investmentAccounts + " / " + s.chequeAccounts);
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }
}

