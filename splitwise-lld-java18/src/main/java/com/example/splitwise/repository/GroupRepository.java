package com.example.splitwise.repository;
import com.example.splitwise.model.Group; import java.util.*;
public interface GroupRepository {void save(Group g); Optional<Group> findById(String id);}
