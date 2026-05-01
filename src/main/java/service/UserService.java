package service;

import model.User;

public interface UserService {
    User authenticate(String username, String password);
}