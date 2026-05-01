package service;

import model.RentalTransaction;
import java.util.List;

public interface RentalManagementService {
    boolean rentBook(Long customerId, Long bookId, int daysToRent);
    boolean returnBook(Long transactionId);
    List<RentalTransaction> getAllTransactions();
}