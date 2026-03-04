package com.akshay.signatureapp.repository;

import com.akshay.signatureapp.model.Signature;
import com.akshay.signatureapp.model.User;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SignatureRepository extends JpaRepository<Signature, Long> { 

      // Find all signatures of a signer by signer ID
    List<Signature> findBySignerId(Long signerId);

    // Find all signatures of a document
    List<Signature> findByDocumentId(Long documentId);

    // Find signatures using signer email (nested property)
    List<Signature> findBySigner_Email(String email);

    // Find signatures using User object
    List<Signature> findBySigner(User user);

} 