package controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import model.User;
import service.UserService;
import service.impl.UserServiceImpl;
import util.SessionManager;

import java.io.IOException;

public class LoginFormController {

    @FXML private StackPane root;
    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;

    private final UserService userService = new UserServiceImpl();

    @FXML
    void btnLoginOnAction(ActionEvent event) throws IOException {
        String username = txtUsername.getText();
        String password = txtPassword.getText();

        User loggedInUser = userService.authenticate(username, password);

        if (loggedInUser != null) {
            // Save the user in the session
            SessionManager.setCurrentUser(loggedInUser);

            // Navigate to Dashboard
            Stage stage = (Stage) root.getScene().getWindow();
            stage.setScene(new Scene(FXMLLoader.load(getClass().getResource("/view/DashboardForm.fxml"))));
            stage.centerOnScreen();
        } else {
            new Alert(Alert.AlertType.ERROR, "Invalid Username or Password!").show();
        }
    }
}