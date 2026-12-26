package com.example.wallet.service;

import com.example.wallet.model.User;
import com.example.wallet.repository.UserRepository;

import java.util.UUID;

public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User createUser(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }

        User user = new User(UUID.randomUUID().toString(), name);
        userRepository.save(user);

        return user;
    }

    public User getUser(String userId) {
        return userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found: " + userId));
    }
}
