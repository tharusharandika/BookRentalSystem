package service;

import model.Book;
import java.util.List;

public interface BookManagementService {
    boolean saveBook(Book book);
    boolean updateBook(Book book);
    boolean deleteBook(Long id);
    Book getBookById(Long id);
    List<Book> getAllBooks();
}