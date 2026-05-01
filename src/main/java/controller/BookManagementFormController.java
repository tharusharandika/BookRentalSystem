package controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import model.Book;
import service.BookManagementService;
import service.impl.BookManagementServiceImpl;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;

import java.io.IOException;
import java.util.List;

public class BookManagementFormController {

    @FXML private TextField txtSearch; // The new search bar

    // The master list that holds all data in the background
    private ObservableList<Book> masterBookList = FXCollections.observableArrayList();

    @FXML private AnchorPane root;
    @FXML private TextField txtId;
    @FXML private TextField txtTitle;
    @FXML private TextField txtAuthor;
    @FXML private TextField txtCategory;
    @FXML private TextField txtQty;

    @FXML private TableView<Book> tblBooks;
    @FXML private TableColumn<Book, Long> colId;
    @FXML private TableColumn<Book, String> colTitle;
    @FXML private TableColumn<Book, String> colAuthor;
    @FXML private TableColumn<Book, String> colCategory;
    @FXML private TableColumn<Book, Integer> colQty;

    // Connect to our Business Logic layer
    private final BookManagementService bookService = new BookManagementServiceImpl();

    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colTitle.setCellValueFactory(new PropertyValueFactory<>("title"));
        colAuthor.setCellValueFactory(new PropertyValueFactory<>("author"));
        colCategory.setCellValueFactory(new PropertyValueFactory<>("category"));
        colQty.setCellValueFactory(new PropertyValueFactory<>("qtyOnHand"));

        // 1. Fetch data from DB and put it in the master list
        loadAllBooks();

        // 2. Wrap the ObservableList in a FilteredList (initially display all data)
        FilteredList<Book> filteredData = new FilteredList<>(masterBookList, b -> true);

        // 3. Set the filter Predicate whenever the filter changes.
        txtSearch.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredData.setPredicate(book -> {
                // If filter text is empty, display all books.
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }

                // Compare title, author, category, and ID of every book with filter text.
                String lowerCaseFilter = newValue.toLowerCase();

                if (book.getTitle().toLowerCase().contains(lowerCaseFilter)) {
                    return true; // Filter matches title
                } else if (book.getAuthor().toLowerCase().contains(lowerCaseFilter)) {
                    return true; // Filter matches author
                } else if (book.getCategory().toLowerCase().contains(lowerCaseFilter)) {
                    return true; // Filter matches category
                } else if (String.valueOf(book.getId()).contains(lowerCaseFilter)) {
                    return true; // Filter matches ID
                }
                return false; // Does not match
            });
        });

        // 4. Wrap the FilteredList in a SortedList to allow column sorting
        SortedList<Book> sortedData = new SortedList<>(filteredData);

        // 5. Bind the SortedList comparator to the TableView comparator
        sortedData.comparatorProperty().bind(tblBooks.comparatorProperty());

        // 6. Add sorted (and filtered) data to the table
        tblBooks.setItems(sortedData);

        // Form filling logic on click
        tblBooks.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                txtId.setText(String.valueOf(newSelection.getId()));
                txtTitle.setText(newSelection.getTitle());
                txtAuthor.setText(newSelection.getAuthor());
                txtCategory.setText(newSelection.getCategory());
                txtQty.setText(String.valueOf(newSelection.getQtyOnHand()));
            }
        });
    }

    private void loadAllBooks() {
        // Instead of setting items on the table directly, we just update the master list.
        // The FilteredList and TableView will automatically detect the changes and update the UI!
        masterBookList.clear();
        masterBookList.addAll(bookService.getAllBooks());
    }

    @FXML
    void btnSaveOnAction(ActionEvent event) {
        Book book = new Book(null, txtTitle.getText(), txtAuthor.getText(), txtCategory.getText(), Integer.parseInt(txtQty.getText()));
        if (bookService.saveBook(book)) {
            new Alert(Alert.AlertType.INFORMATION, "Book Saved Successfully!").show();
            loadAllBooks();
            clearFields();
        } else {
            new Alert(Alert.AlertType.ERROR, "Failed to Save Book!").show();
        }
    }

    @FXML
    void btnUpdateOnAction(ActionEvent event) {
        Book book = new Book(Long.parseLong(txtId.getText()), txtTitle.getText(), txtAuthor.getText(), txtCategory.getText(), Integer.parseInt(txtQty.getText()));
        if (bookService.updateBook(book)) {
            new Alert(Alert.AlertType.INFORMATION, "Book Updated Successfully!").show();
            loadAllBooks();
            clearFields();
        } else {
            new Alert(Alert.AlertType.ERROR, "Failed to Update Book!").show();
        }
    }

    @FXML
    void btnDeleteOnAction(ActionEvent event) {
        if (bookService.deleteBook(Long.parseLong(txtId.getText()))) {
            new Alert(Alert.AlertType.INFORMATION, "Book Deleted Successfully!").show();
            loadAllBooks();
            clearFields();
        } else {
            new Alert(Alert.AlertType.ERROR, "Failed to Delete Book!").show();
        }
    }

    @FXML
    void btnBackOnAction(ActionEvent event) throws IOException {
        Stage stage = (Stage) root.getScene().getWindow();
        stage.setScene(new Scene(FXMLLoader.load(getClass().getResource("/view/DashboardForm.fxml"))));
    }

    private void clearFields() {
        txtId.clear();
        txtTitle.clear();
        txtAuthor.clear();
        txtCategory.clear();
        txtQty.clear();
    }
}