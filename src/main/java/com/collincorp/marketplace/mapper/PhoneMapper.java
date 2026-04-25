package com.collincorp.marketplace.mapper;

import com.collincorp.marketplace.dto.request.PhoneDto;
import com.collincorp.marketplace.dto.response.PhoneResponseDto;
import com.collincorp.marketplace.entity.*;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PhoneMapper {

    // ENTITY → DTO
    @Mapping(target = "images", expression = "java(mapImages(phone.getImages()))")
    @Mapping(target = "specification", source = "specification")
    @Mapping(target = "contactInfo", source = "contactInfo")

    PhoneResponseDto toResponseDto(Phone phone);

    List<PhoneResponseDto> toResponseDtoList(List<Phone> phones);

    // DTO → ENTITY
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "reviews", ignore = true)
    @Mapping(target = "images", ignore = true)
    @Mapping(target = "averageRating", ignore = true)
    @Mapping(target = "reviewCount", ignore = true)
    @Mapping(target = "deleted", ignore = true)

    @Mapping(target = "specification", ignore = true)
    @Mapping(target = "contactInfo", ignore = true)

    Phone toEntity(PhoneDto dto);

    // -------- CUSTOM METHODS --------

    default List<String> mapImages(List<Image> images) {
        if (images == null) return List.of();
        return images.stream()
                .map(Image::getImageUrl)
                .toList();
    }

}
