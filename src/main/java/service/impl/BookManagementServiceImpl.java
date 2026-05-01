package service.impl;

import model.Book;
import repository.BookRepository;
import repository.impl.BookRepositoryImpl;
import service.BookManagementService;

import java.util.List;

public class BookManagementServiceImpl implements BookManagementService {

    private final BookRepository bookRepository = new BookRepositoryImpl();

    @Override
    public boolean saveBook(Book book) {
        return bookRepository.save(book);
    }

    @Override
    public boolean updateBook(Book book) {
        return bookRepository.update(book);
    }

    @Override
    public boolean deleteBook(Long id) {
        return bookRepository.delete(id);
    }

    @Override
    public Book getBookById(Long id) {
        return bookRepository.findById(id);
    }

    @Override
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }
}