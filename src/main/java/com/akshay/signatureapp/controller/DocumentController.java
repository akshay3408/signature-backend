package com.akshay.signatureapp.controller;

import com.akshay.signatureapp.dto.DocumentResponseDTO;
import com.akshay.signatureapp.exception.ResourceNotFoundException;
import com.akshay.signatureapp.model.Document;
import com.akshay.signatureapp.model.User;
import com.akshay.signatureapp.service.DocumentService;
import com.akshay.signatureapp.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile; 
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.Path;
import java.util.List; 

@RestController
@RequestMapping("/api/docs")
@CrossOrigin(origins = "*", allowedHeaders = "*", methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE, RequestMethod.OPTIONS})
@RequiredArgsConstructor 
@Slf4j
public class DocumentController { 
    
    private final DocumentService documentService;
    private final UserService userService; 

     // DELETE DOCUMENT API
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteDocument(
            @PathVariable Long id,
            @AuthenticationPrincipal String userEmail) {

        log.info("Delete document request received. ID: {} User: {}", id, userEmail);

        User user = userService.getUserByEmail(userEmail);

        documentService.deleteDocument(id, user);

        return ResponseEntity.ok("Document deleted successfully");
    }

    // Upload Document
    @PostMapping("/upload")
    public ResponseEntity<?> uploadDocument(
       @RequestParam("file") MultipartFile file,
       @AuthenticationPrincipal String userEmail) throws IOException {

        log.info("Upload document request received for user: {}", userEmail);

        // Check if user is authenticated (reject null, blank, or anonymousUser)
        if (userEmail == null || userEmail.isBlank() || userEmail.equals("anonymousUser")) {
            log.error("Upload attempted without valid authentication");
            return ResponseEntity.status(401)
                    .body("{\"error\":\"unauthorized\",\"message\":\"Authentication required. Please send Authorization: Bearer <token> header\"}");
        }

        User user = userService.getUserByEmail(userEmail);

        Document document = documentService.uploadDocument(file, user);

        DocumentResponseDTO response = DocumentResponseDTO.builder()
                .id(document.getId())
                .name(document.getName())
                .fileType(document.getFileType())
                .uploadedAt(document.getUploadedAt())
                .ownerId(user.getId())
                .ownerName(user.getName())
                .ownerEmail(user.getEmail())
                .build();

        return ResponseEntity.ok(response);
    }

    // Get All Documents
    @GetMapping
    public ResponseEntity<List<DocumentResponseDTO>> getMyDocuments(
            @AuthenticationPrincipal String userEmail) {

        User user = userService.getUserByEmail(userEmail);

        List<DocumentResponseDTO> documents = documentService.getDocumentsByOwner(user);

        return ResponseEntity.ok(documents);
    } 

    @GetMapping("/{id}/info")
    public ResponseEntity<DocumentResponseDTO> getDocumentInfo(
            @PathVariable Long id,
            @AuthenticationPrincipal String userEmail) {

        log.info("Get document info request. ID: {} User: {}", id, userEmail);

        User user = userService.getUserByEmail(userEmail);

        DocumentResponseDTO response =
                documentService.getDocumentInfo(id, user);

        return ResponseEntity.ok(response);
    } 

    // Download Document (public)
    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> downloadDocument(@PathVariable Long id) throws IOException {

        log.info("Public download request received for document ID: {}", id);

        Document doc = documentService.getDocumentByIdPublic(id);

        Path path = Paths.get(doc.getFilePath()).normalize();

        Resource resource = new UrlResource(path.toUri());

        if (!resource.exists()) {
            throw new ResourceNotFoundException("File not found");
        }

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + doc.getName() + "\"")
                .body(resource);
    }
} 