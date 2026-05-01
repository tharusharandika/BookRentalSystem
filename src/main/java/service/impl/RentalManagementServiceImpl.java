package service.impl;

import model.Book;
import model.Customer;
import model.RentalTransaction;
import org.hibernate.Session;
import org.hibernate.Transaction;
import repository.RentalTransactionRepository;
import repository.impl.RentalTransactionRepositoryImpl;
import service.RentalManagementService;
import util.HibernateUtil;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class RentalManagementServiceImpl implements RentalManagementService {

    private final RentalTransactionRepository rentalRepository = new RentalTransactionRepositoryImpl();
    private static final double DAILY_FINE_RATE = 50.0; // Standard fine per overdue day

    @Override
    public boolean rentBook(Long customerId, Long bookId, int daysToRent) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();

            Customer customer = session.get(Customer.class, customerId);
            Book book = session.get(Book.class, bookId);

            // 1. Check if book is available
            if (book == null || customer == null || book.getQtyOnHand() <= 0) {
                return false;
            }

            // 2. Decrease book quantity
            book.setQtyOnHand(book.getQtyOnHand() - 1);
            session.merge(book);

            // 3. Create the Rental Record
            RentalTransaction rental = new RentalTransaction();
            rental.setCustomer(customer);
            rental.setBook(book);
            rental.setIssueDate(LocalDate.now());
            rental.setDueDate(LocalDate.now().plusDays(daysToRent));
            rental.setStatus("ACTIVE");

            session.persist(rental);

            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean returnBook(Long transactionId) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();

            RentalTransaction rental = session.get(RentalTransaction.class, transactionId);
            if (rental == null || rental.getStatus().equals("RETURNED")) return false;

            // 1. Mark as returned and set date
            rental.setStatus("RETURNED");
            rental.setReturnDate(LocalDate.now());

            // 2. Calculate fine if overdue
            if (rental.getReturnDate().isAfter(rental.getDueDate())) {
                long daysLate = ChronoUnit.DAYS.between(rental.getDueDate(), rental.getReturnDate());
                rental.setFineAmount(daysLate * DAILY_FINE_RATE);
            }

            // 3. Increase book quantity
            Book book = rental.getBook();
            book.setQtyOnHand(book.getQtyOnHand() + 1);

            session.merge(book);
            session.merge(rental);

            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public List<RentalTransaction> getAllTransactions() {
        return rentalRepository.findAll();
    }
}