package com.example.prescriptionapp.service;

import com.example.prescriptionapp.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository userRepository;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public boolean authenticate(String username, String password) {
        return userRepository.findByUsername(username)
                .map(u -> password != null && password.equals(u.getPassword()))
                .orElse(false);
    }
}
