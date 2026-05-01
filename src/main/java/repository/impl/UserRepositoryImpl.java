package repository.impl;

import model.User;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import repository.UserRepository;
import util.HibernateUtil;

import java.util.List;

public class UserRepositoryImpl implements UserRepository {

    @Override
    public User findByUsername(String username) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<User> query = session.createQuery("FROM User WHERE username = :user", User.class);
            query.setParameter("user", username);
            return query.uniqueResult();
        }
    }

    @Override
    public boolean save(User entity) {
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
    public boolean update(User entity) { return false; }
    @Override
    public boolean delete(Long id) { return false; }
    @Override
    public User findById(Long id) { return null; }
    @Override
    public List<User> findAll() { return null; }
}