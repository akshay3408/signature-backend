package com.akshay.signatureapp.controller;

import org.springframework.beans.factory.annotation.Autowired; 
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile; 
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import com.akshay.signatureapp.dto.SignatureRequest;
import com.akshay.signatureapp.model.Signature;
import com.akshay.signatureapp.model.SignatureStatus;
import com.akshay.signatureapp.model.User;
import com.akshay.signatureapp.repository.SignatureRepository;
import com.akshay.signatureapp.service.SignatureService;

import io.jsonwebtoken.io.IOException;

import java.util.List; 

@RestController
@RequestMapping("/api/signatures")
@CrossOrigin(origins = "*", allowedHeaders = "*", methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE, RequestMethod.OPTIONS})
public class SignatureController {

    @Autowired
    private SignatureRepository repository; 

    @Autowired
    private SignatureRepository signatureRepository;

    @Autowired
    private SignatureService signatureService;

    @PostMapping(value = "/place", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Signature placeSignature(
        
            @RequestParam Long documentId,
            @RequestParam float xCoordinate,
            @RequestParam float yCoordinate,
            @RequestParam int pageNumber,
            @RequestParam MultipartFile file,
            Authentication authentication) {

        String email = authentication.getName();

        return signatureService.createSignatureWithFile(
                documentId, xCoordinate, yCoordinate, pageNumber, file, email);
    }

    @GetMapping
    public List<Signature> getAll() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Signature getById(@PathVariable Long id) {
        return repository.findById(id).orElse(null);
    }

    @PutMapping("/{id}/status")
    public Signature updateStatus(
            @PathVariable Long id,
            @RequestParam SignatureStatus status) {

        Signature signature = repository.findById(id)
                .orElseThrow();

        signature.setStatus(status);

        return repository.save(signature);
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id) {

        repository.deleteById(id);

        return "Deleted successfully";
    } 

    @PostMapping("/sign/{id}")
public ResponseEntity<String> signPdf(
        @PathVariable Long id
) throws Exception {

    Signature signature =
            signatureRepository.findById(id)
                    .orElseThrow();

    String path =
            signatureService.generateSignedPdf(signature);

    return ResponseEntity.ok(path);
    }
} 