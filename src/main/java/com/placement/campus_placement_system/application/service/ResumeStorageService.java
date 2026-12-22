package com.placement.campus_placement_system.application.service;

import com.placement.campus_placement_system.exception.BusinessRuleException;
import com.placement.campus_placement_system.exception.ResourceNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.UUID;

/**
 * Handles secure PDF-only resume storage with size checks, magic-byte verification,
 * server-generated UUID filenames, and strict path-traversal protection.
 */
@Slf4j
@Service
public class ResumeStorageService {

    private static final byte[] PDF_MAGIC = new byte[]{'%', 'P', 'D', 'F', '-'};

    private final Path storageRoot;
    private final long maxBytes;

    public ResumeStorageService(
            @Value("${app.upload.resume-dir:uploads/resumes}") String resumeDir,
            @Value("${app.upload.max-resume-size-mb:5}") long maxSizeMb
    ) {
        this.storageRoot = Paths.get(resumeDir).toAbsolutePath().normalize();
        this.maxBytes = maxSizeMb * 1024L * 1024L;
    }

    public StoredFile storePdf(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessRuleException("Resume file must not be empty");
        }
        if (file.getSize() > maxBytes) {
            throw new BusinessRuleException("Resume file exceeds maximum allowed size of " + (maxBytes / (1024 * 1024)) + " MB");
        }

        String rawName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "resume.pdf";
        String sanitizedOriginal = Paths.get(rawName).getFileName().toString();
        if (!sanitizedOriginal.toLowerCase().endsWith(".pdf")) {
            throw new BusinessRuleException("Only PDF resume files are allowed");
        }

        String contentType = file.getContentType();
        if (contentType != null && !contentType.equalsIgnoreCase("application/pdf")
                && !contentType.equalsIgnoreCase("application/octet-stream")) {
            throw new BusinessRuleException("Invalid content type. Only application/pdf is allowed");
        }

        verifyPdfMagicBytes(file);

        try {
            Files.createDirectories(storageRoot);
            String serverFileName = "resume_" + UUID.randomUUID() + ".pdf";
            Path target = storageRoot.resolve(serverFileName).normalize();
            if (!target.startsWith(storageRoot)) {
                throw new BusinessRuleException("Invalid resume storage path");
            }
            try (InputStream is = file.getInputStream()) {
                Files.copy(is, target, StandardCopyOption.REPLACE_EXISTING);
            }
            log.info("Stored resume file securely as {}", serverFileName);
            return new StoredFile(serverFileName, sanitizedOriginal);
        } catch (IOException ex) {
            log.error("Failed to store resume file", ex);
            throw new RuntimeException("Could not store resume file", ex);
        }
    }

    public Resource loadAsResource(String storedFileName) {
        if (storedFileName == null || storedFileName.isBlank()) {
            throw new ResourceNotFoundException("No resume uploaded for this application");
        }
        Path filePath = storageRoot.resolve(storedFileName).normalize();
        if (!filePath.startsWith(storageRoot)) {
            throw new BusinessRuleException("Invalid resume path");
        }
        try {
            Resource resource = new UrlResource(filePath.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new ResourceNotFoundException("Resume file not found on server");
            }
            return resource;
        } catch (MalformedURLException ex) {
            throw new ResourceNotFoundException("Resume file not found on server");
        }
    }

    private void verifyPdfMagicBytes(MultipartFile file) {
        try (InputStream is = file.getInputStream()) {
            byte[] header = new byte[PDF_MAGIC.length];
            int read = is.read(header);
            if (read < PDF_MAGIC.length || !Arrays.equals(header, PDF_MAGIC)) {
                throw new BusinessRuleException("Uploaded file is not a valid PDF document");
            }
        } catch (IOException ex) {
            throw new BusinessRuleException("Could not read uploaded resume file");
        }
    }

    public record StoredFile(String storedFileName, String originalFileName) {
    }
}
