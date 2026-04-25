package com.collincorp.marketplace.service;

public interface RefreshTokenService {

    String createRefreshToken(String email);

    String validateAndGenerateNewAccessToken(String refreshToken);

    void logout(String email);
}