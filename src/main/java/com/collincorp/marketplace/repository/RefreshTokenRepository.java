package com.collincorp.marketplace.repository;

import com.collincorp.marketplace.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByToken(String token);

    Optional<RefreshToken> findTopByEmailAndRevokedFalseOrderByExpiryDateDesc(String email);

    List<RefreshToken> findAllByEmailAndRevokedFalse(String email);

    void deleteByEmail(String email);
}
