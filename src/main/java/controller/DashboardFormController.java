package controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import util.SessionManager;

import java.io.IOException;
import javafx.scene.control.Button;
import util.SessionManager;

public class DashboardFormController {

    @FXML
    private StackPane root;
    @FXML
    private Button btnManageBooks;

    public void initialize() {
        // Enforce Roles
        if (SessionManager.getCurrentUser() != null) {
            String role = SessionManager.getCurrentUser().getRole();
            if (role.equals("STAFF")) {
                btnManageBooks.setDisable(true); // Staff cannot manage books
                btnManageBooks.setText("Manage Books (Admin Only)");
            }
        }
    }

    @FXML
    void btnManageBooksOnAction(ActionEvent event) throws IOException {
        setUi("/view/BookManagementForm.fxml");
    }

    @FXML
    void btnManageCustomersOnAction(ActionEvent event) throws IOException {
        setUi("/view/CustomerManagementForm.fxml");
    }

    @FXML
    void btnRentalsOnAction(ActionEvent event) throws IOException {
        setUi("/view/RentalManagementForm.fxml");
    }

    private void setUi(String location) throws IOException {
        Stage stage = (Stage) root.getScene().getWindow();
        stage.setScene(new Scene(FXMLLoader.load(getClass().getResource(location))));
        stage.centerOnScreen();
    }
}