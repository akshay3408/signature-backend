package com.akshay.signatureapp.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "documents")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Document { 
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;        // Original file name
    private String filePath;    // Path in local storage
    private String fileType;    // PDF / docx etc.

    @ManyToOne
    @JoinColumn(name = "owner_id")
    private User owner;         // Reference to user who uploaded

    private LocalDateTime uploadedAt;
} 