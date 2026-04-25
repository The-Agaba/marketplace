package com.collincorp.marketplace.service.impl;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageService {

    @Value("${app.file.upload-dir}")
    private String uploadDir;

    @Value("${app.file.base-url}")
    private String baseUrl;

    @Value("${app.cloudinary.cloud-name:}")
    private String cloudName;

    @Value("${app.cloudinary.url:}")
    private String cloudinaryUrl;

    @Value("${app.cloudinary.api-key:}")
    private String apiKey;

    @Value("${app.cloudinary.api-secret:}")
    private String apiSecret;

    private Cloudinary cloudinary;

    private static final Set<String> ALLOWED_TYPES =
            Set.of("image/jpeg", "image/png", "image/webp");

    private static final long MAX_SIZE = 5 * 1024 * 1024;

    private Cloudinary getCloudinary() {
        if (cloudinary == null && isCloudinaryConfigured()) {
            if (cloudinaryUrl != null && !cloudinaryUrl.isBlank()) {
                cloudinary = new Cloudinary(cloudinaryUrl);
            } else {
                cloudinary = new Cloudinary(ObjectUtils.asMap(
                        "cloud_name", cloudName,
                        "api_key", apiKey,
                        "api_secret", apiSecret
                ));
            }
        }
        return cloudinary;
    }

    public String upload(MultipartFile file) {

        try {
            if (file.isEmpty()) {
                throw new RuntimeException("Empty file");
            }

            if (!ALLOWED_TYPES.contains(file.getContentType())) {
                throw new RuntimeException("Only images allowed (jpg/png/webp)");
            }

            if (file.getSize() > MAX_SIZE) {
                throw new RuntimeException("File too large (max 5MB)");
            }

            // Use Cloudinary if configured, otherwise local storage
            if (isCloudinaryConfigured()) {
                return uploadToCloudinary(file);
            } else {
                return uploadLocally(file);
            }

        } catch (Exception e) {
            throw new RuntimeException("Upload failed: " + e.getMessage());
        }
    }

    private boolean isCloudinaryConfigured() {
        if (cloudinaryUrl != null && !cloudinaryUrl.isBlank()) {
            return true;
        }

        return cloudName != null && !cloudName.isEmpty() &&
               apiKey != null && !apiKey.isEmpty() &&
               apiSecret != null && !apiSecret.isEmpty();
    }

    private String uploadToCloudinary(MultipartFile file) throws IOException {
        Cloudinary cloud = getCloudinary();
        Map uploadResult = cloud.uploader().upload(file.getBytes(),
                ObjectUtils.asMap("folder", "marketplace/phones"));

        return (String) uploadResult.get("secure_url");
    }

    private String uploadLocally(MultipartFile file) throws IOException {
        String extension = getExtension(file.getOriginalFilename());
        String filename = UUID.randomUUID() + extension;

        Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(uploadPath);

        Path target = uploadPath.resolve(filename);
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

        return baseUrl + filename;
    }

    private String getExtension(String name) {
        if (name == null || !name.contains(".")) return "";
        return name.substring(name.lastIndexOf("."));
    }
}
