package com.akshay.signatureapp.exception;

public class ResourceNotFoundException extends RuntimeException { 
    
    public ResourceNotFoundException(String message) {
        super(message);
    }
} 