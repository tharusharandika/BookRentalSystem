package repository;

import model.User;

public interface UserRepository extends CrudRepository<User, Long> {
    User findByUsername(String username);
}