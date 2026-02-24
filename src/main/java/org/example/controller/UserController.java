package org.example.controller;

import org.example.model.User;
import org.example.service.UserService;

import java.util.Optional;

public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    public User registerUser(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }
        return userService.createUser(user);
    }

    public Optional<User> findUserByEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return Optional.empty();
        }
        return userService.findByEmail(email);
    }

    public Optional<User> findUserByCpf(String cpf) {
        if (cpf == null || cpf.trim().isEmpty()) {
            return Optional.empty();
        }
        return userService.findByCpf(cpf);
    }

    public Optional<User> authenticateUser(String email, String password) {
        if (email == null || email.trim().isEmpty() || 
            password == null || password.trim().isEmpty()) {
            return Optional.empty();
        }
        return userService.authenticate(email, password);
    }

    public int getTotalUsersRegistered() {
        return userService.getTotalUsersRegistered();
    }
}
