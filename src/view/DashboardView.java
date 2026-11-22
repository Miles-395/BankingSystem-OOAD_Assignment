package view;

import model.BankTeller;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;

/** Code for DashboardView.fxml: a side menu and the selected screen in the centre. */
public class DashboardView extends BaseView {
    @FXML
    private BorderPane mainPane;
    @FXML
    private Label userLabel;
    @FXML
    private Button overviewButton;
    @FXML
    private Button customersButton;
    @FXML
    private Button accountsButton;
    @FXML
    private Button transactionsButton;
    @FXML
    private Button interestButton;

    @Override
    protected void start() {
        BankTeller teller = context.getLoginController().getCurrentTeller();
        userLabel.setText("Logged in as\n" + teller.getFullName() + " (" + teller.getStaffId() + ")");
        showOverview();
    }

    // One method for each menu button (onAction in DashboardView.fxml)

    @FXML
    private void showOverview() {
        showScreen("OverviewView.fxml", overviewButton);
    }

    @FXML
    private void showCustomers() {
        showScreen("CustomerView.fxml", customersButton);
    }

    @FXML
    private void showAccounts() {
        showScreen("AccountView.fxml", accountsButton);
    }

    @FXML
    private void showTransactions() {
        showScreen("TransactionView.fxml", transactionsButton);
    }

    @FXML
    private void showInterest() {
        showScreen("InterestView.fxml", interestButton);
    }

    @FXML
    private void handleLogout() {
        context.getLoginController().logout();
        navigator.showLogin();
    }

    /**
     * Loads a screen from its FXML file and shows it in the middle of the window.
     * The screen is loaded again each time, so it always shows fresh data.
     */
    private void showScreen(String fxmlFile, Button menuButton) {
        Button[] buttons = {overviewButton, customersButton, accountsButton, transactionsButton, interestButton};
        for (Button b : buttons) {
            b.getStyleClass().remove("selected");
        }
        menuButton.getStyleClass().add("selected");
        try {
            BaseView screen = BaseView.load(fxmlFile, context, navigator);
            mainPane.setCenter(screen.getView());
        } catch (Exception e) {
            showError("Could not open " + fxmlFile + ": " + e.getMessage());
        }
    }
}


