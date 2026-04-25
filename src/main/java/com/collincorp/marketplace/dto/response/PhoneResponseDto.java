package com.collincorp.marketplace.dto.response;

import lombok.*;
import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PhoneResponseDto {

    private Long id;
    private String brand;
    private String model;
    private BigDecimal price;
    private String condition;
    private String description;
    private Integer updateYears;
    private String displayDetails;
    private String extraDescription;
    private Double averageRating;
    private Integer reviewCount;

    private SpecificationDto specification;
    private ContactInfoDto contactInfo;
    private List<String> images;
}