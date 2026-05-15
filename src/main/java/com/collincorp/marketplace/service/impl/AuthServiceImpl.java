package com.collincorp.marketplace.service.impl;

import com.collincorp.marketplace.dto.response.AuthResponse;
import com.collincorp.marketplace.dto.request.GoogleLoginDto;
import com.collincorp.marketplace.dto.request.LoginDto;
import com.collincorp.marketplace.dto.request.UpdateCredentialsDto;
import com.collincorp.marketplace.dto.request.UpdateProfileDto;
import com.collincorp.marketplace.dto.request.UserDto;
import com.collincorp.marketplace.dto.response.PublicContactInfoDto;
import com.collincorp.marketplace.entity.Role;
import com.collincorp.marketplace.entity.User;
import com.collincorp.marketplace.exception.BadRequestException;
import com.collincorp.marketplace.repository.UserRepository;
import com.collincorp.marketplace.security.JwtService;
import com.collincorp.marketplace.service.AuthService;
import com.collincorp.marketplace.service.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${app.google.client-id:}")
    private String googleClientId;

    @Override
    @Transactional
    public void register(UserDto dto) {

        if (userRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new BadRequestException("Email already exists");
        }

        User user = User.builder()
                .name(dto.getName())
                .email(dto.getEmail())
                .password(passwordEncoder.encode(dto.getPassword()))
                .role(Role.ROLE_USER)
                .createdAt(LocalDateTime.now())
                .build();

        userRepository.save(user);
    }

    @Override
    @Transactional
    public AuthResponse login(LoginDto dto) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        dto.getEmail(),
                        dto.getPassword()));

        if (!authentication.isAuthenticated()) {
            throw new BadRequestException("Invalid credentials");
        }

        User user = userRepository.findByEmail(dto.getEmail())
                .orElseThrow(() -> new BadRequestException("User not found"));

        String accessToken = jwtService.generateToken(
                user.getEmail(),
                user.getRole().name());
        String refreshToken = refreshTokenService.createRefreshToken(user.getEmail());

        return new AuthResponse(accessToken, refreshToken);
    }

    @Override
    @Transactional
    public AuthResponse googleLogin(GoogleLoginDto dto) {
        if (googleClientId == null || googleClientId.isBlank()) {
            throw new BadRequestException("Google login is not configured");
        }

        String url = "https://oauth2.googleapis.com/tokeninfo?id_token=" + dto.getIdToken();
        @SuppressWarnings("unchecked")
        Map<String, Object> tokenInfo = restTemplate.getForObject(url, Map.class);

        if (tokenInfo == null || tokenInfo.isEmpty()) {
            throw new BadRequestException("Invalid Google token");
        }

        Object audienceValue = tokenInfo.get("aud");
        String audience = audienceValue == null ? null : audienceValue.toString();
        if (!googleClientId.equals(audience)) {
            throw new BadRequestException("Google token audience mismatch");
        }

        Object emailValue = tokenInfo.get("email");
        String email = emailValue == null ? null : emailValue.toString();
        Object verified = tokenInfo.get("email_verified");
        if (email == null || email.isBlank() || !"true".equalsIgnoreCase(String.valueOf(verified))) {
            throw new BadRequestException("Google email is not verified");
        }

        User user = userRepository.findByEmail(email)
                .orElseGet(() -> userRepository.save(User.builder()
                        .name(email.contains("@") ? email.substring(0, email.indexOf('@')) : email)
                        .email(email)
                        .password(passwordEncoder.encode(UUID.randomUUID().toString()))
                        .role(Role.ROLE_USER)
                        .createdAt(LocalDateTime.now())
                        .build()));

        String accessToken = jwtService.generateToken(user.getEmail(), user.getRole().name());
        String refreshToken = refreshTokenService.createRefreshToken(user.getEmail());
        return new AuthResponse(accessToken, refreshToken);
    }

    @Override
    @Transactional
    public AuthResponse updateCredentials(String currentEmail, UpdateCredentialsDto dto) {
        User user = userRepository.findByEmail(currentEmail)
                .orElseThrow(() -> new BadRequestException("User not found"));

        if (!passwordEncoder.matches(dto.getCurrentPassword(), user.getPassword())) {
            throw new BadRequestException("Current password is incorrect");
        }

        if (!currentEmail.equalsIgnoreCase(dto.getNewEmail())
                && userRepository.findByEmail(dto.getNewEmail()).isPresent()) {
            throw new BadRequestException("Email already exists");
        }

        user.setEmail(dto.getNewEmail());
        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        userRepository.save(user);

        refreshTokenService.logout(currentEmail);
        String accessToken = jwtService.generateToken(user.getEmail(), user.getRole().name());
        String refreshToken = refreshTokenService.createRefreshToken(user.getEmail());
        return new AuthResponse(accessToken, refreshToken);
    }

    @Override
    @Transactional
    public void updateProfile(String currentEmail, UpdateProfileDto dto) {
        User user = userRepository.findByEmail(currentEmail)
                .orElseThrow(() -> new BadRequestException("User not found"));

        if (dto.getName() != null && !dto.getName().isBlank()) {
            user.setName(dto.getName());
        }
        // Allow email change if new email is provided and not taken by someone else
        if (dto.getEmail() != null && !dto.getEmail().isBlank()
                && !dto.getEmail().equalsIgnoreCase(currentEmail)) {
            if (userRepository.findByEmail(dto.getEmail()).isPresent()) {
                throw new BadRequestException("Email already in use");
            }
            user.setEmail(dto.getEmail());
        }
        user.setPhoneNumber(dto.getPhoneNumber());
        user.setWhatsappNumber(dto.getWhatsappNumber());
        user.setFacebookLink(dto.getFacebookLink());
        user.setInstagramLink(dto.getInstagramLink());
        user.setTwitterLink(dto.getTwitterLink());

        userRepository.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDto getProfile(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadRequestException("User not found"));

        return UserDto.builder()
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .phoneNumber(user.getPhoneNumber())
                .whatsappNumber(user.getWhatsappNumber())
                .facebookLink(user.getFacebookLink())
                .instagramLink(user.getInstagramLink())
                .twitterLink(user.getTwitterLink())
                .build();
    }

    @Override
    public PublicContactInfoDto getPublicContactInfo() {
        User admin = userRepository.findByEmail("balozi@gmail.com")
                .orElseGet(() -> userRepository.findAll().stream()
                        .filter(u -> u.getRole() == Role.ROLE_ADMIN)
                        .findFirst()
                        .orElse(null));

        if (admin != null) {
            return PublicContactInfoDto.builder()
                    .email(admin.getEmail())
                    .phoneNumber(admin.getPhoneNumber())
                    .whatsappNumber(admin.getWhatsappNumber())
                    .facebookLink(admin.getFacebookLink())
                    .instagramLink(admin.getInstagramLink())
                    .twitterLink(admin.getTwitterLink())
                    .build();
        }
        return PublicContactInfoDto.builder().build();
    }
}
