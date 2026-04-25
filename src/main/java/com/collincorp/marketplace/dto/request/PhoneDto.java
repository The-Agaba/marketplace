package com.collincorp.marketplace.dto.request;

import lombok.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PhoneDto {

    private Long id;

    @NotBlank(message = "Brand is required")
    @Size(max = 100, message = "Brand must not exceed 100 characters")
    private String brand;

    @NotBlank(message = "Model is required")
    @Size(max = 100, message = "Model must not exceed 100 characters")
    private String model;

    @NotNull(message = "Price is required")
    @Positive(message = "Price must be positive")
    @DecimalMax(value = "99999999.99", message = "Price is too high")
    private BigDecimal price;

    @NotBlank(message = "Condition is required")
    private String condition;

    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    private String description;

    @Min(value = 0, message = "Update years cannot be negative")
    @Max(value = 10, message = "Update years cannot exceed 10")
    private Integer updateYears;

    @Size(max = 500)
    private String displayDetails;

    @Size(max = 500)
    private String extraDescription;

    private SpecificationDto specification;
    private ContactInfoDto contactInfo;

    private List<String> images;

    private Double averageRating;
}