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
import model.RentalTransaction;
import service.RentalManagementService;
import service.impl.RentalManagementServiceImpl;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.collections.ObservableList;
import javafx.stage.FileChooser;
import java.io.File;
import java.io.PrintWriter;

import java.io.IOException;
import java.time.LocalDate;

public class RentalManagementFormController {
    @FXML private TextField txtSearch;
    private ObservableList<RentalTransaction> masterRentalList = FXCollections.observableArrayList();

    @FXML private AnchorPane root;
    @FXML private TextField txtCustomerId;
    @FXML private TextField txtBookId;
    @FXML private TextField txtDays;

    // Fields for the return section
    @FXML private TextField txtTransactionId;

    // Table components
    @FXML private TableView<RentalTransaction> tblRentals;
    @FXML private TableColumn<RentalTransaction, Long> colTxId;
    @FXML private TableColumn<RentalTransaction, String> colCustomerName;
    @FXML private TableColumn<RentalTransaction, String> colBookTitle;
    @FXML private TableColumn<RentalTransaction, LocalDate> colIssueDate;
    @FXML private TableColumn<RentalTransaction, LocalDate> colDueDate;
    @FXML private TableColumn<RentalTransaction, LocalDate> colReturnDate;
    @FXML private TableColumn<RentalTransaction, Double> colFine;
    @FXML private TableColumn<RentalTransaction, String> colStatus;

    // Connect to the service layer
    private final RentalManagementService rentalService = new RentalManagementServiceImpl();

    public void initialize() {
        colTxId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colCustomerName.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getCustomer().getName()));
        colBookTitle.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getBook().getTitle()));
        colIssueDate.setCellValueFactory(new PropertyValueFactory<>("issueDate"));
        colDueDate.setCellValueFactory(new PropertyValueFactory<>("dueDate"));
        colReturnDate.setCellValueFactory(new PropertyValueFactory<>("returnDate"));
        colFine.setCellValueFactory(new PropertyValueFactory<>("fineAmount"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        loadAllTransactions();

        // 1. Wrap the ObservableList in a FilteredList
        FilteredList<RentalTransaction> filteredData = new FilteredList<>(masterRentalList, b -> true);

        // 2. Set the filter Predicate whenever the filter changes
        txtSearch.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredData.setPredicate(rental -> {
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }

                String lowerCaseFilter = newValue.toLowerCase();

                // Search by Customer Name
                if (rental.getCustomer().getName().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                }
                // Search by Book Title
                else if (rental.getBook().getTitle().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                }
                // Search by Status (ACTIVE or RETURNED)
                else if (rental.getStatus().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                }
                // Search by Transaction ID
                else if (String.valueOf(rental.getId()).contains(lowerCaseFilter)) {
                    return true;
                }
                return false;
            });
        });

        // 3. Wrap the FilteredList in a SortedList
        SortedList<RentalTransaction> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(tblRentals.comparatorProperty());

        // 4. Add sorted and filtered data to the table
        tblRentals.setItems(sortedData);

        // Click listener
        tblRentals.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newValue) -> {
            if (newValue != null && newValue.getStatus().equals("ACTIVE")) {
                txtTransactionId.setText(String.valueOf(newValue.getId()));
            } else {
                txtTransactionId.clear();
            }
        });
    }

    private void loadAllTransactions() {
        masterRentalList.clear();
        masterRentalList.addAll(rentalService.getAllTransactions());
    }

    @FXML
    void btnIssueBookOnAction(ActionEvent event) {
        try {
            Long customerId = Long.parseLong(txtCustomerId.getText());
            Long bookId = Long.parseLong(txtBookId.getText());
            int days = Integer.parseInt(txtDays.getText());

            if (rentalService.rentBook(customerId, bookId, days)) {
                new Alert(Alert.AlertType.INFORMATION, "Book Issued Successfully!").show();
                loadAllTransactions();
                txtCustomerId.clear();
                txtBookId.clear();
                txtDays.clear();
            } else {
                new Alert(Alert.AlertType.ERROR, "Issue Failed! Check IDs or Book Stock.").show();
            }
        } catch (NumberFormatException e) {
            new Alert(Alert.AlertType.WARNING, "Please enter valid numeric IDs and Days.").show();
        }
    }

    @FXML
    void btnProcessReturnOnAction(ActionEvent event) {
        try {
            Long transactionId = Long.parseLong(txtTransactionId.getText());

            if (rentalService.returnBook(transactionId)) {
                new Alert(Alert.AlertType.INFORMATION, "Book Returned Successfully! Check table for fines.").show();
                loadAllTransactions();
                txtTransactionId.clear();
            } else {
                new Alert(Alert.AlertType.ERROR, "Return Failed! ID might be invalid or already returned.").show();
            }
        } catch (NumberFormatException e) {
            new Alert(Alert.AlertType.WARNING, "Please select an active transaction or enter a valid ID.").show();
        }
    }

    @FXML
    void btnBackOnAction(ActionEvent event) throws IOException {
        Stage stage = (Stage) root.getScene().getWindow();
        stage.setScene(new Scene(FXMLLoader.load(getClass().getResource("/view/DashboardForm.fxml"))));
    }

    @FXML
    void btnExportReportOnAction(ActionEvent event) {
        // 1. Open a "Save File" dialog so the user can choose where to save the report
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Rental Report");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files (*.csv)", "*.csv"));

        // Default file name
        fileChooser.setInitialFileName("Rental_Report_" + LocalDate.now() + ".csv");

        File file = fileChooser.showSaveDialog(root.getScene().getWindow());

        if (file != null) {
            try (PrintWriter writer = new PrintWriter(file)) {
                // 2. Write the CSV Headers (Column Names)
                writer.println("Transaction ID,Customer Name,Book Title,Issue Date,Due Date,Return Date,Fine Amount,Status");

                // 3. Loop through whatever is CURRENTLY visible in the table (respects the search filter!)
                for (RentalTransaction rental : tblRentals.getItems()) {

                    // Handle null return dates so it doesn't print "null" in Excel
                    String returnDateStr = (rental.getReturnDate() != null) ? rental.getReturnDate().toString() : "Not Returned";

                    // 4. Write the data row by row, separated by commas
                    writer.printf("%d,%s,%s,%s,%s,%s,%.2f,%s\n",
                            rental.getId(),
                            rental.getCustomer().getName(),
                            rental.getBook().getTitle(),
                            rental.getIssueDate().toString(),
                            rental.getDueDate().toString(),
                            returnDateStr,
                            rental.getFineAmount(),
                            rental.getStatus()
                    );
                }

                new Alert(Alert.AlertType.INFORMATION, "Report successfully exported to:\n" + file.getAbsolutePath()).show();

            } catch (Exception e) {
                e.printStackTrace();
                new Alert(Alert.AlertType.ERROR, "An error occurred while saving the report.").show();
            }
        }
    }
}