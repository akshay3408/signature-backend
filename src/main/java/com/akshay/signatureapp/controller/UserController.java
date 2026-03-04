package com.akshay.signatureapp.controller;

import com.akshay.signatureapp.model.User;
import com.akshay.signatureapp.service.UserService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController { 
    @Autowired
    private UserService userService;

    // Register new user
    @PostMapping("/register")
    public User register(@RequestBody User user) {
        return userService.register(user);
    } 

    // Get logged-in user profile (JWT required)
    @GetMapping("/profile")
    public String getProfile(Authentication authentication) {
        return "Logged in user: " + authentication.getName();
    }
} 