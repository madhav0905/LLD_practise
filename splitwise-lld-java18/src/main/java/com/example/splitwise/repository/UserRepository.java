package com.example.splitwise.repository;
import com.example.splitwise.model.User; import java.util.*;
public interface UserRepository {void save(User u); Optional<User> findById(String id);}
