package com.akshay.signatureapp.dto;

import java.time.LocalDateTime;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DocumentResponseDTO { 
    private Long id;

    private String name;

    private String fileType;

    private LocalDateTime uploadedAt;

    private Long ownerId;

    private String ownerName;

    private String ownerEmail;
} 