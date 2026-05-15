package com.collincorp.marketplace.service.impl;

import com.collincorp.marketplace.dto.request.PhoneDto;
import com.collincorp.marketplace.dto.response.PhoneResponseDto;
import com.collincorp.marketplace.entity.ContactInfo;
import com.collincorp.marketplace.entity.Image;
import com.collincorp.marketplace.entity.Phone;
import com.collincorp.marketplace.exception.ResourceNotFoundException;
import com.collincorp.marketplace.mapper.PhoneMapper;
import com.collincorp.marketplace.repository.PhoneRepository;
import com.collincorp.marketplace.repository.PhoneSpecifications;
import com.collincorp.marketplace.repository.ReviewRepository;
import com.collincorp.marketplace.service.PhoneService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PhoneServiceImpl implements PhoneService {

    private final PhoneRepository phoneRepository;
    private final ReviewRepository reviewRepository;
    private final PhoneMapper phoneMapper;
    private final FileStorageService fileStorageService;

    private static final int MAX_PAGE_SIZE = 50;

    @Override
    @Transactional
    public PhoneResponseDto createPhoneWithImages(PhoneDto dto, List<MultipartFile> files) {
        Phone phone = phoneMapper.toEntity(dto);
        applyDto(phone, dto);
        attachImages(phone, files);

        Phone saved = phoneRepository.save(phone);
        return toResponseDto(saved);
    }

    @Override
    @Transactional
    public PhoneResponseDto updatePhone(Long id, PhoneDto dto, List<MultipartFile> files) {
        Phone phone = phoneRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Phone not found with id: " + id));

        applyDto(phone, dto);
        attachImages(phone, files);

        Phone saved = phoneRepository.save(phone);
        return toResponseDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PhoneResponseDto> getAllPhones(int page, int size) {
        return searchPhones(null, null, null, null, "createdAt", "desc", page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PhoneResponseDto> searchPhones(
            String brand,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            String condition,
            String sortBy,
            String sortDirection,
            int page,
            int size
    ) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);

        Sort sort = buildSort(sortBy, sortDirection);
        Pageable pageable = PageRequest.of(safePage, safeSize, sort);

        Specification<Phone> spec = Specification
                .where(PhoneSpecifications.notDeleted())
                .and(PhoneSpecifications.brandContains(brand))
                .and(PhoneSpecifications.conditionEquals(condition))
                .and(PhoneSpecifications.priceGte(minPrice))
                .and(PhoneSpecifications.priceLte(maxPrice));

        return phoneRepository.findAll(spec, pageable).map(this::toResponseDto);
    }

    @Override
    @Transactional(readOnly = true)
    public PhoneResponseDto getPhoneById(Long id) {
        // Use a native query or bypass @Where if it's causing issues with finding the record
        Phone phone = phoneRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Phone not found with id: " + id));
        return toResponseDto(phone);
    }

    @Override
    @Transactional
    public void deletePhone(Long id) {
        // Use native query to check — bypasses @Where(deleted=false) filter
        // so we can detect if phone exists at all (not just non-deleted)
        phoneRepository.findByIdIgnoreFilter(id)
                .orElseThrow(() -> new ResourceNotFoundException("Phone not found with id: " + id));
        phoneRepository.softDeleteById(id);
    }

    private void applyDto(Phone phone, PhoneDto dto) {
        phone.setBrand(dto.getBrand());
        phone.setModel(dto.getModel());
        phone.setPrice(dto.getPrice());
        phone.setCondition(dto.getCondition());
        phone.setDescription(dto.getDescription());
        phone.setUpdateYears(dto.getUpdateYears());
        phone.setDisplayDetails(dto.getDisplayDetails());
        phone.setExtraDescription(dto.getExtraDescription());

        if (dto.getSpecification() != null) {
            com.collincorp.marketplace.entity.Specification spec = phone.getSpecification();
            if (spec == null) {
                spec = com.collincorp.marketplace.entity.Specification.builder().phone(phone).build();
            }
            spec.setRam(dto.getSpecification().getRam());
            spec.setStorage(dto.getSpecification().getStorage());
            spec.setBattery(dto.getSpecification().getBattery());
            spec.setCamera(dto.getSpecification().getCamera());
            spec.setPhone(phone);
            phone.setSpecification(spec);
        }

        if (dto.getContactInfo() != null) {
            ContactInfo contactInfo = phone.getContactInfo();
            if (contactInfo == null) {
                contactInfo = ContactInfo.builder().phone(phone).build();
            }
            contactInfo.setPhoneNumber(dto.getContactInfo().getPhoneNumber());
            contactInfo.setWhatsappNumber(dto.getContactInfo().getWhatsappNumber());
            contactInfo.setPhone(phone);
            phone.setContactInfo(contactInfo);
        }

        if (phone.getAverageRating() == null) {
            phone.setAverageRating(0.0);
        }
        if (phone.getReviewCount() == null) {
            phone.setReviewCount(0);
        }
    }

    private void attachImages(Phone phone, List<MultipartFile> files) {
        if (files == null || files.isEmpty()) {
            return;
        }

        List<Image> images = files.stream()
                .map(file -> Image.builder()
                        .imageUrl(fileStorageService.upload(file))
                        .phone(phone)
                        .build())
                .toList();

        if (phone.getImages() == null) {
            phone.setImages(images);
        } else {
            phone.getImages().addAll(images);
        }
    }

    private Sort buildSort(String sortBy, String sortDirection) {
        String direction = sortDirection == null ? "desc" : sortDirection;
        Sort.Direction safeDirection = "asc".equalsIgnoreCase(direction)
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;

        String field = switch (sortBy == null ? "createdAt" : sortBy.toLowerCase()) {
            case "brand" -> "brand";
            case "model" -> "model";
            case "price" -> "price";
            case "rating" -> "averageRating";
            case "reviewcount" -> "reviewCount";
            default -> "createdAt";
        };

        return Sort.by(safeDirection, field);
    }

    private PhoneResponseDto toResponseDto(Phone phone) {
        PhoneResponseDto dto = phoneMapper.toResponseDto(phone);
        dto.setAverageRating(phone.getAverageRating() == null ? 0.0 : phone.getAverageRating());
        dto.setReviewCount(phone.getReviewCount() == null ? 0 : phone.getReviewCount());

        if ((dto.getReviewCount() == 0 || dto.getAverageRating() == 0.0) && phone.getId() != null) {
            List<com.collincorp.marketplace.entity.Review> reviews = reviewRepository.findByPhoneId(phone.getId());
            if (!reviews.isEmpty()) {
                double averageRating = reviews.stream()
                        .mapToInt(com.collincorp.marketplace.entity.Review::getRating)
                        .average()
                        .orElse(0.0);
                dto.setAverageRating(averageRating);
                dto.setReviewCount(reviews.size());
            }
        }

        return dto;
    }
}
