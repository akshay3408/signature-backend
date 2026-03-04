package com.akshay.signatureapp.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.akshay.signatureapp.dto.SignatureRequest;
import com.akshay.signatureapp.model.Document;
import com.akshay.signatureapp.model.Signature;
import com.akshay.signatureapp.model.SignatureStatus;
import com.akshay.signatureapp.model.User;
import com.akshay.signatureapp.pdf.PdfSignatureService;
import com.akshay.signatureapp.repository.DocumentRepository;
import com.akshay.signatureapp.repository.SignatureRepository;
import com.akshay.signatureapp.repository.UserRepository;

import java.io.File;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import com.akshay.signatureapp.service.*; // adjust if your package is different

import io.jsonwebtoken.io.IOException;
import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor
public class SignatureService { 
    @Autowired
    private SignatureRepository repository; 

    // This is new methods 

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
     private UserRepository userRepository; 

     @Autowired
    private PdfSignatureService pdfSignatureService; 

    public String generateSignedPdf(Signature signature) throws Exception {

    String originalPdf =
            signature.getDocument().getFilePath();

    String signatureImage =
            signature.getSignatureImagePath();

    float x = signature.getXCoordinate();
    float y = signature.getYCoordinate();

    int page = signature.getPageNumber();

    return pdfSignatureService.signPdf(
            originalPdf,
            signatureImage,
            x,
            y,
            page
    );
} 




    public Signature createSignature(SignatureRequest request, String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow();

        Document document = documentRepository
                .findById(request.getDocumentId())
                .orElseThrow();

        Signature signature = new Signature();

        signature.setDocument(document);
        signature.setSigner(user);

        signature.setXCoordinate(request.getX());
        signature.setYCoordinate(request.getY());

        signature.setPageNumber(request.getPage());

        signature.setStatus(SignatureStatus.PENDING);

        signature.setSignedAt(LocalDateTime.now());

        return repository.save(signature);
    } 

    public Signature createSignatureWithFile(
            Long documentId,
            float x,
            float y,
            int page,
            MultipartFile file,
            String email) {

        try {

            // 1. Get User
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // 2. Get Document
            Document document = documentRepository.findById(documentId)
                    .orElseThrow(() -> new RuntimeException("Document not found"));

            // 3. Create upload folder if not exists


            // String uploadDir = "uploads/signatures/"; 
            String uploadDir = System.getProperty("user.dir") + "/uploads/signatures/";

            File dir = new File(uploadDir);

            if (!dir.exists()) {
                dir.mkdirs();
            }

            // 4. Generate unique file name
            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();

            File destination = new File(uploadDir + fileName);

            // 5. Save file to folder
            file.transferTo(destination);

            // 6. Create Signature entity
            Signature signature = new Signature();

            signature.setDocument(document);
            signature.setSigner(user);

            signature.setXCoordinate(x);
            signature.setYCoordinate(y);

            signature.setPageNumber(page);

            // IMPORTANT: make sure this field exists in Signature entity
            signature.setSignatureImagePath(uploadDir + fileName);

            signature.setStatus(SignatureStatus.PENDING);

            signature.setSignedAt(LocalDateTime.now());

            // 7. Save to database
            return repository.save(signature);

        } catch (Exception e) {
            throw new RuntimeException("Error saving signature: " + e.getMessage());
        }
    }

    public List<Signature> getSignature(String email) {

    User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("User not found"));

    List<Signature> signatures = repository.findBySignerId(user.getId());

    if (signatures.isEmpty()) {
        throw new RuntimeException("Signature not found");
    }

    return signatures;
    } 

    // GET all signatures
    public List<Signature> getAllSignatures() {
        return repository.findAll();
    }

    // GET signature by id
    public Optional<Signature> getSignatureById(Long id) {
        return repository.findById(id);
    }

    // SAVE signature
    public Signature saveSignature(Signature signature) {
        return repository.save(signature);
    }

    // DELETE signature
    public void deleteSignature(Long id) {
        repository.deleteById(id);
    }

    @PutMapping("/{id}/status")
public Signature updateSignatureStatus(
        @PathVariable Long id,
        @RequestParam SignatureStatus status) {

    Signature signature = repository.findById(id)
            .orElseThrow(() -> new RuntimeException("Signature not found"));

    signature.setStatus(status);

    return repository.save(signature);
    }
} 