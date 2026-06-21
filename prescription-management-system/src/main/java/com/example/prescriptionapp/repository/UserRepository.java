package com.example.prescriptionapp.repository;

import com.example.prescriptionapp.model.User;
import java.util.Optional;

public interface UserRepository {
    Optional<User> findByUsername(String username);
    long count();
    User save(User user);
}
