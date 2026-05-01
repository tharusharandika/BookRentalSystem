package controller;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import model.Customer;
import service.CustomerManagementService;
import service.impl.CustomerManagementServiceImpl;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.collections.ObservableList;

import java.io.IOException;
import java.time.LocalDate;

public class CustomerManagementFormController {
    @FXML private TextField txtSearch;
    private ObservableList<Customer> masterCustomerList = FXCollections.observableArrayList();

    @FXML private AnchorPane root;
    @FXML private TextField txtId, txtName, txtContact, txtEmail;
    @FXML private TableView<Customer> tblCustomers;
    @FXML private TableColumn<Customer, Long> colId;
    @FXML private TableColumn<Customer, String> colName, colContact, colEmail;
    @FXML private TableColumn<Customer, LocalDate> colDate;

    // Connect to our Business Logic layer
    private final CustomerManagementService customerService = new CustomerManagementServiceImpl();

    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colContact.setCellValueFactory(new PropertyValueFactory<>("contact"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("registeredDate"));

        loadAllCustomers();

        // 1. Wrap the ObservableList in a FilteredList
        FilteredList<Customer> filteredData = new FilteredList<>(masterCustomerList, b -> true);

        // 2. Set the filter Predicate whenever the filter changes
        txtSearch.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredData.setPredicate(customer -> {
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }

                String lowerCaseFilter = newValue.toLowerCase();

                if (customer.getName().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                } else if (customer.getContact().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                } else if (customer.getEmail().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                } else if (String.valueOf(customer.getId()).contains(lowerCaseFilter)) {
                    return true;
                }
                return false;
            });
        });

        // 3. Wrap the FilteredList in a SortedList
        SortedList<Customer> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(tblCustomers.comparatorProperty());

        // 4. Add sorted and filtered data to the table
        tblCustomers.setItems(sortedData);

        // Click listener
        tblCustomers.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newValue) -> {
            if (newValue != null) {
                txtId.setText(String.valueOf(newValue.getId()));
                txtName.setText(newValue.getName());
                txtContact.setText(newValue.getContact());
                txtEmail.setText(newValue.getEmail());
            }
        });
    }

    private void loadAllCustomers() {
        masterCustomerList.clear();
        masterCustomerList.addAll(customerService.getAllCustomers());
    }

    @FXML
    void btnSaveOnAction(ActionEvent event) {
        Customer customer = new Customer(null, txtName.getText(), txtContact.getText(), txtEmail.getText(), LocalDate.now());
        if (customerService.saveCustomer(customer)) {
            new Alert(Alert.AlertType.INFORMATION, "Customer Saved!").show();
            loadAllCustomers();
            clearFields();
        }
    }

    @FXML
    void btnUpdateOnAction(ActionEvent event) {
        Customer customer = new Customer(Long.parseLong(txtId.getText()), txtName.getText(), txtContact.getText(), txtEmail.getText(), LocalDate.now());
        if (customerService.updateCustomer(customer)) {
            new Alert(Alert.AlertType.INFORMATION, "Customer Updated!").show();
            loadAllCustomers();
            clearFields();
        }
    }

    @FXML
    void btnDeleteOnAction(ActionEvent event) {
        if (customerService.deleteCustomer(Long.parseLong(txtId.getText()))) {
            new Alert(Alert.AlertType.INFORMATION, "Customer Deleted!").show();
            loadAllCustomers();
            clearFields();
        }
    }

    @FXML
    void btnBackOnAction(ActionEvent event) throws IOException {
        Stage stage = (Stage) root.getScene().getWindow();
        stage.setScene(new Scene(FXMLLoader.load(getClass().getResource("/view/DashboardForm.fxml"))));
    }

    private void clearFields() {
        txtId.clear();
        txtName.clear();
        txtContact.clear();
        txtEmail.clear();
    }
}