package com.akshay.signatureapp.utils;

import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;

@Component
public class FileStorageUtil { 
    private final String UPLOAD_DIR = "uploads";

    public FileStorageUtil() throws IOException {
        Files.createDirectories(Paths.get(UPLOAD_DIR));
    }

    public String saveFile(MultipartFile file) throws IOException {
        String filename = System.currentTimeMillis() + "_" + file.getOriginalFilename();
        Path filePath = Paths.get(UPLOAD_DIR, filename);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
        return filePath.toString();
    }

    public File getFile(String filePath) {
        return new File(filePath);
    }
} 