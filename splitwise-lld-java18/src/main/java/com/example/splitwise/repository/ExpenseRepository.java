package com.example.splitwise.repository;
import com.example.splitwise.model.Expense; import java.util.*;
public interface ExpenseRepository {void save(Expense e); List<Expense> findByGroupId(String id);}
