package view;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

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

