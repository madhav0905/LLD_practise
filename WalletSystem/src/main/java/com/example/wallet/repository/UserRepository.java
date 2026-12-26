package com.example.wallet.repository;

import com.example.wallet.model.User;
import java.util.Optional;

public interface UserRepository {
    void save(User user);
    Optional<User> findById(String userId);
}
