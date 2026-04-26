package com.collincorp.marketplace.controller;

import com.collincorp.marketplace.dto.response.ApiResponse;
import com.collincorp.marketplace.dto.response.PublicContactInfoDto;
import com.collincorp.marketplace.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class PublicController {

    private final AuthService authService;

    @GetMapping("/contact-info")
    public ApiResponse<PublicContactInfoDto> getContactInfo() {
        PublicContactInfoDto info = authService.getPublicContactInfo();
        return ApiResponse.<PublicContactInfoDto>builder()
                .success(true)
                .message("Contact info retrieved successfully")
                .data(info)
                .build();
    }
}
