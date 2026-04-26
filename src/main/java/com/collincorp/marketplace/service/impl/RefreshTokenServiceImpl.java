package com.collincorp.marketplace.service.impl;

import com.collincorp.marketplace.entity.RefreshToken;
import com.collincorp.marketplace.entity.User;
import com.collincorp.marketplace.repository.RefreshTokenRepository;
import com.collincorp.marketplace.repository.UserRepository;
import com.collincorp.marketplace.security.JwtService;
import com.collincorp.marketplace.service.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private final RefreshTokenRepository repository;
    private final JwtService jwtService;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public void logout(String email) {
        repository.findAllByEmailAndRevokedFalse(email)
                .forEach(token -> {
                    token.setRevoked(true);
                    repository.save(token);
                });
    }

    @Override
    @Transactional
    public String createRefreshToken(String email) {
        repository.deleteByEmail(email);

        String token = UUID.randomUUID().toString();

        RefreshToken refreshToken = RefreshToken.builder()
                .token(token)
                .email(email)
                .expiryDate(LocalDateTime.now().plusDays(7))
                .build();

        repository.save(refreshToken);

        return token;
    }

    @Override
    @Transactional(readOnly = true)
    public String validateAndGenerateNewAccessToken(String refreshToken) {

        RefreshToken token = repository.findByToken(refreshToken)
                .orElseThrow(() -> new RuntimeException("Invalid refresh token"));

        if (token.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Refresh token expired");
        }

        // Get user role from database instead of hardcoding
        User user = userRepository.findByEmail(token.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        return jwtService.generateToken(token.getEmail(), user.getRole().name());
    }
}
