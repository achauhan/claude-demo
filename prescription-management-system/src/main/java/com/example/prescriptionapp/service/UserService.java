package com.example.prescriptionapp.service;

import com.example.prescriptionapp.model.User;
import com.example.prescriptionapp.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepo) {
        this.userRepository = userRepo;
        if (userRepo.count() == 0) {
            userRepo.save(new User("admin", "adminpass", "ROLE_USER,ROLE_ADMIN"));
        }
    }

    public User register(String username, String rawPassword) {
        return userRepository.save(new User(username, rawPassword, "ROLE_USER"));
    }
}
