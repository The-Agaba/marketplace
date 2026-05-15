package com.collincorp.marketplace.service;

import com.collincorp.marketplace.dto.response.AuthResponse;
import com.collincorp.marketplace.dto.request.GoogleLoginDto;
import com.collincorp.marketplace.dto.request.LoginDto;
import com.collincorp.marketplace.dto.request.UpdateCredentialsDto;
import com.collincorp.marketplace.dto.request.UpdateProfileDto;
import com.collincorp.marketplace.dto.request.UserDto;
import com.collincorp.marketplace.dto.response.PublicContactInfoDto;

public interface AuthService {
    void register(UserDto dto);
    AuthResponse login(LoginDto dto);
    AuthResponse googleLogin(GoogleLoginDto dto);
    AuthResponse updateCredentials(String currentEmail, UpdateCredentialsDto dto);
    void updateProfile(String currentEmail, UpdateProfileDto dto);
    UserDto getProfile(String email);
    PublicContactInfoDto getPublicContactInfo();
}
