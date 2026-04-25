package com.collincorp.marketplace.service;

import com.collincorp.marketplace.dto.request.PhoneDto;
import com.collincorp.marketplace.dto.response.PhoneResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.math.BigDecimal;

public interface PhoneService {

    PhoneResponseDto createPhoneWithImages(PhoneDto dto, List<MultipartFile> files);

    PhoneResponseDto updatePhone(Long id, PhoneDto dto, List<MultipartFile> files);

    Page<PhoneResponseDto> getAllPhones(int page, int size);

    Page<PhoneResponseDto> searchPhones(String brand, BigDecimal minPrice, BigDecimal maxPrice, String condition, String sortBy, String sortDirection, int page, int size);

    PhoneResponseDto getPhoneById(Long id);

    void deletePhone(Long id);
}
