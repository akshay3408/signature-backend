package com.akshay.signatureapp;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
@RestController
public class HomeController { 

    @GetMapping("/")
    public String home() {
        return "Welcome Akshay! Signature App Running 🚀";
    }
} 