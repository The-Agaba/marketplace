package com.collincorp.marketplace.controller;

import com.collincorp.marketplace.dto.request.GoogleLoginDto;
import com.collincorp.marketplace.dto.request.LoginDto;
import com.collincorp.marketplace.dto.request.UpdateCredentialsDto;
import com.collincorp.marketplace.dto.request.UpdateProfileDto;
import com.collincorp.marketplace.dto.request.UserDto;
import com.collincorp.marketplace.dto.response.ApiResponse;
import com.collincorp.marketplace.dto.response.AuthResponse;
import com.collincorp.marketplace.dto.request.RefreshTokenRequest;
import com.collincorp.marketplace.service.AuthService;
import com.collincorp.marketplace.service.RefreshTokenService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final RefreshTokenService refreshTokenService;

    @PostMapping("/register")
    public ApiResponse<Void> register(@Valid @RequestBody UserDto dto) {
        authService.register(dto);
        return ApiResponse.<Void>builder()
                .success(true)
                .message("User registered successfully")
                .data(null)
                .build();
    }

    @PostMapping("/login")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginDto dto) {
        AuthResponse authResponse = authService.login(dto);
        return ApiResponse.<AuthResponse>builder()
                .success(true)
                .message("Login successful")
                .data(authResponse)
                .build();
    }

    @PostMapping("/google")
    public ApiResponse<AuthResponse> googleLogin(@Valid @RequestBody GoogleLoginDto dto) {
        AuthResponse authResponse = authService.googleLogin(dto);
        return ApiResponse.<AuthResponse>builder()
                .success(true)
                .message("Google login successful")
                .data(authResponse)
                .build();
    }

    @PostMapping("/refresh")
    public ApiResponse<String> refreshToken(@RequestBody RefreshTokenRequest request) {
        String newAccessToken = refreshTokenService.validateAndGenerateNewAccessToken(request.getRefreshToken());
        return ApiResponse.<String>builder()
                .success(true)
                .message("Token refreshed successfully")
                .data(newAccessToken)
                .build();
    }

    @PostMapping("/logout")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<Void> logout(Authentication authentication) {
        refreshTokenService.logout(authentication.getName());
        return ApiResponse.<Void>builder()
                .success(true)
                .message("Logged out successfully")
                .data(null)
                .build();
    }

    @PutMapping("/me/credentials")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<AuthResponse> updateCredentials(
            Authentication authentication,
            @Valid @RequestBody UpdateCredentialsDto dto
    ) {
        AuthResponse authResponse = authService.updateCredentials(authentication.getName(), dto);
        return ApiResponse.<AuthResponse>builder()
                .success(true)
                .message("Credentials updated successfully")
                .data(authResponse)
                .build();
    }

    @PutMapping("/me/profile")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<Void> updateProfile(
            Authentication authentication,
            @RequestBody UpdateProfileDto dto
    ) {
        authService.updateProfile(authentication.getName(), dto);
        return ApiResponse.<Void>builder()
                .success(true)
                .message("Profile updated successfully")
                .data(null)
                .build();
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<UserDto> getMe(Authentication authentication) {
        UserDto userDto = authService.getProfile(authentication.getName());
        return ApiResponse.<UserDto>builder()
                .success(true)
                .message("User profile fetched successfully")
                .data(userDto)
                .build();
    }
}
