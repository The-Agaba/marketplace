package com.collincorp.marketplace.controller;

import com.collincorp.marketplace.dto.request.PhoneDto;
import com.collincorp.marketplace.dto.response.ApiResponse;
import com.collincorp.marketplace.dto.response.PhoneResponseDto;
import com.collincorp.marketplace.service.PhoneService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/phones")
@RequiredArgsConstructor
public class PhoneController {

    private final PhoneService phoneService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<PhoneResponseDto> createPhone(
            @Valid @RequestPart("phone") PhoneDto dto,
            @RequestPart(value = "images", required = false) List<MultipartFile> files
    ) {
        PhoneResponseDto saved = phoneService.createPhoneWithImages(dto, files);
        return ApiResponse.<PhoneResponseDto>builder()
                .success(true)
                .message("Phone created successfully")
                .data(saved)
                .build();
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<PhoneResponseDto> updatePhone(
            @PathVariable Long id,
            @Valid @RequestPart("phone") PhoneDto dto,
            @RequestPart(value = "images", required = false) List<MultipartFile> files
    ) {
        PhoneResponseDto updated = phoneService.updatePhone(id, dto, files);
        return ApiResponse.<PhoneResponseDto>builder()
                .success(true)
                .message("Phone updated successfully")
                .data(updated)
                .build();
    }

    @GetMapping
    public ApiResponse<Page<PhoneResponseDto>> getPhones(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String condition,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDirection
    ) {
        return ApiResponse.<Page<PhoneResponseDto>>builder()
                .success(true)
                .message("Phones fetched successfully")
                .data(phoneService.searchPhones(brand, minPrice, maxPrice, condition, sortBy, sortDirection, page, size))
                .build();
    }

    @GetMapping("/search")
    public ApiResponse<Page<PhoneResponseDto>> searchPhones(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String condition,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDirection
    ) {
        return ApiResponse.<Page<PhoneResponseDto>>builder()
                .success(true)
                .message("Phones searched successfully")
                .data(phoneService.searchPhones(brand, minPrice, maxPrice, condition, sortBy, sortDirection, page, size))
                .build();
    }

    @GetMapping("/{id}")
    public ApiResponse<PhoneResponseDto> getPhone(@PathVariable Long id) {
        return ApiResponse.<PhoneResponseDto>builder()
                .success(true)
                .message("Phone fetched successfully")
                .data(phoneService.getPhoneById(id))
                .build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<String> deletePhone(@PathVariable Long id) {
        phoneService.deletePhone(id);
        return ApiResponse.<String>builder()
                .success(true)
                .message("Phone deleted successfully")
                .data(null)
                .build();
    }
}
