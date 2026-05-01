package repository.impl;

import model.RentalTransaction;
import org.hibernate.Session;
import org.hibernate.Transaction;
import repository.RentalTransactionRepository;
import util.HibernateUtil;

import java.util.List;

public class RentalTransactionRepositoryImpl implements RentalTransactionRepository {

    @Override
    public boolean save(RentalTransaction entity) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.persist(entity);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            return false;
        }
    }

    @Override
    public boolean update(RentalTransaction entity) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.merge(entity);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            return false;
        }
    }

    @Override
    public boolean delete(Long id) {
        // We generally shouldn't delete transaction histories, but keeping it for the interface
        return false;
    }

    @Override
    public RentalTransaction findById(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(RentalTransaction.class, id);
        }
    }

    @Override
    public List<RentalTransaction> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            // We use 'JOIN FETCH' to pull the related Book and Customer data eagerly
            return session.createQuery("SELECT r FROM RentalTransaction r JOIN FETCH r.book JOIN FETCH r.customer", RentalTransaction.class).list();
        }
    }
}