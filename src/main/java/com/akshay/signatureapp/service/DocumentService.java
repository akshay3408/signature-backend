package com.akshay.signatureapp.service;

import com.akshay.signatureapp.dto.DocumentResponseDTO;
import com.akshay.signatureapp.exception.ResourceNotFoundException;
import com.akshay.signatureapp.model.Document;
import com.akshay.signatureapp.model.User;
import com.akshay.signatureapp.repository.DocumentRepository;
import com.akshay.signatureapp.utils.FileStorageUtil;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentService { 
    private final DocumentRepository documentRepository;
    private final FileStorageUtil fileStorageUtil; 

    public Resource downloadDocument(Long documentId, User user) throws IOException {

    log.info("Download request for document ID: {} by user: {}", documentId, user.getEmail());

    Document document = documentRepository.findById(documentId)
            .orElseThrow(() -> new ResourceNotFoundException("Document not found"));

    // Ownership validation
    if (!document.getOwner().getId().equals(user.getId())) {
        log.error("Unauthorized download attempt. User: {} Document ID: {}", user.getEmail(), documentId);
        throw new ResourceNotFoundException("Unauthorized access");
    }

    Path filePath = Paths.get(document.getFilePath()).normalize();

    Resource resource = new UrlResource(filePath.toUri());

    if (!resource.exists()) {
        log.error("File not found on disk: {}", document.getFilePath());
        throw new ResourceNotFoundException("File not found");
    }

    log.info("File ready for download: {}", document.getName());

    return resource;
}

    // DELETE DOCUMENT METHOD
    public void deleteDocument(Long documentId, User user) {

        log.info("Delete request for document ID: {} by user: {}", documentId, user.getEmail());

        // Step 1: Find document
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Document not found with ID: " + documentId));

        // Step 2: Ownership validation
        if (!document.getOwner().getId().equals(user.getId())) {
            log.error("Unauthorized delete attempt by user: {}", user.getEmail());
            throw new ResourceNotFoundException("Unauthorized access");
        }

        // Step 3: Delete file from disk
        try {
            Path filePath = Paths.get(document.getFilePath());
            Files.deleteIfExists(filePath);

            log.info("File deleted from disk: {}", filePath);

        } catch (Exception e) {

            log.error("Failed to delete file from disk: {}", document.getFilePath());

            throw new RuntimeException("Failed to delete file");
        }

        // Step 4: Delete from database
        documentRepository.delete(document);

        log.info("Document record deleted from database. ID: {}", documentId);
    }


    public Document uploadDocument(MultipartFile file, User owner) throws IOException {
        
        if (file.isEmpty()) {
        throw new RuntimeException("File cannot be empty");
    }

    if (!file.getContentType().equals("application/pdf")) {
        throw new RuntimeException("Only PDF files allowed");
    }

    String path = fileStorageUtil.saveFile(file);

    Document doc = Document.builder()
            .name(file.getOriginalFilename())
            .filePath(path)
            .fileType(file.getContentType())
            .owner(owner)
            .uploadedAt(LocalDateTime.now())
            .build();

    return documentRepository.save(doc);
    } 

    public Document getDocumentById(Long id, User owner) {
        
         Document doc = documentRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Document not found"));

    if (!doc.getOwner().getId().equals(owner.getId())) {
        throw new ResourceNotFoundException("Unauthorized access");
    }

    return doc;

    }

    // Public document fetch without ownership validation (for public downloads)
    public Document getDocumentByIdPublic(Long id) {
        return documentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found"));
    }

    public DocumentResponseDTO getDocumentInfo(Long documentId, User owner) {

        log.info("Fetching document info ID: {} for user: {}", documentId, owner.getEmail());

        Document doc = documentRepository.findById(documentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Document not found with id: " + documentId));

        // Security check
        if (!doc.getOwner().getId().equals(owner.getId())) {
            throw new ResourceNotFoundException("Unauthorized access");
        }

        return convertToDTO(doc);
    }

    public List<DocumentResponseDTO> getDocumentsByOwner(User owner) {

    return documentRepository.findByOwner(owner)
            .stream()
            .map(doc -> DocumentResponseDTO.builder()
                    .id(doc.getId())
                    .name(doc.getName())
                    .fileType(doc.getFileType())
                    .uploadedAt(doc.getUploadedAt())
                    .ownerId(doc.getOwner().getId())
                    .ownerName(doc.getOwner().getName())
                    .ownerEmail(doc.getOwner().getEmail())
                    .build())
            .toList();
    } 

    private DocumentResponseDTO convertToDTO(Document doc) {

    return DocumentResponseDTO.builder()
            .id(doc.getId())
            .name(doc.getName())
            .fileType(doc.getFileType())
            .uploadedAt(doc.getUploadedAt())
            .ownerId(doc.getOwner().getId())
            .ownerName(doc.getOwner().getName())
            .ownerEmail(doc.getOwner().getEmail())
            .build();
    }

} 