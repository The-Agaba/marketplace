package com.collincorp.marketplace.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SpecificationDto {

    private String ram;
    private String storage;
    private String battery;
    private String camera;
}