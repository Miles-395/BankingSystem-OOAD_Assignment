package view;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/** Code for LoginView.fxml, the login screen for bank tellers (Login use case). */
public class LoginView extends BaseView {
    @FXML
    private TextField staffIdField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Label errorLabel;

    @Override
    protected void start() {
        // Nothing to load for the login screen
    }

    /** Runs when the "Log in" button is pressed (onAction="#handleLogin" in the FXML). */
    @FXML
    private void handleLogin() {
        // 1: loginRequest(staffId, password) is sent to the controller; the view only shows the outcome.
        try {
            context.getLoginController().login(staffIdField.getText(), passwordField.getText());
            navigator.showDashboard();
        } catch (Exception e) {
            errorLabel.setText(e.getMessage());
            passwordField.clear();
        }
    }
}

