package com.akshay.signatureapp.repository;

import com.akshay.signatureapp.model.Document;
import com.akshay.signatureapp.model.User;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DocumentRepository extends JpaRepository<Document, Long> { 
    List<Document> findByOwner(User owner);
} 