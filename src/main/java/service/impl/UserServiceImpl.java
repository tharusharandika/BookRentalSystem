package service.impl;

import model.User;
import repository.UserRepository;
import repository.impl.UserRepositoryImpl;
import service.UserService;

public class UserServiceImpl implements UserService {

    private final UserRepository userRepository = new UserRepositoryImpl();

    @Override
    public User authenticate(String username, String password) {
        User user = userRepository.findByUsername(username);
        // Note: In a real app, passwords must be hashed! We are using plain text for simplicity here.
        if (user != null && user.getPassword().equals(password)) {
            return user;
        }
        return null; // Authentication failed
    }
}