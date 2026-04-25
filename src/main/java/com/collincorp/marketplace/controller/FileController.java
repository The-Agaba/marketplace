package com.collincorp.marketplace.controller;

import com.collincorp.marketplace.dto.response.ApiResponse;
import com.collincorp.marketplace.service.impl.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileController {

    private final FileStorageService fileStorageService;

    @PostMapping("/upload")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<String> uploadFile(@RequestParam("file") MultipartFile file) {

        String fileUrl = fileStorageService.upload(file);

        return ApiResponse.<String>builder()
                .success(true)
                .message("File uploaded successfully")
                .data(fileUrl)
                .build();
    }
}