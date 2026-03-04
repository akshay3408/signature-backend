package com.akshay.signatureapp.service;

import com.akshay.signatureapp.model.User;
import com.akshay.signatureapp.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService { 
    @Autowired
    private UserRepository userRepository; 

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    public User register(User user) { 

        user.setPassword(passwordEncoder.encode(user.getPassword()));

        return userRepository.save(user);
    }

    public User getUserByEmail(String userEmail) {
        return userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found: " + userEmail));
    }
} 