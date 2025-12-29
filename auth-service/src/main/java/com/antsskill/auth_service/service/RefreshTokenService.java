package com.antsskill.auth_service.service;

import com.antsskill.auth_service.entity.RefreshToken;
import com.antsskill.auth_service.entity.User;
import com.antsskill.auth_service.repository.RefreshTokenRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class RefreshTokenService {

    private static final long EXPIRY_SECONDS = 7 * 24 * 60 * 60;

    private final RefreshTokenRepository refreshTokenRepository;

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
    }

    @Transactional
    public RefreshToken createOrUpdateRefreshToken(User user) {

        return refreshTokenRepository.findByUser(user)
                .map(existing -> {
                    existing.setToken(UUID.randomUUID().toString());
                    existing.setExpiryDate(
                            Instant.now().plusSeconds(EXPIRY_SECONDS)
                    );
                    existing.setRevoked(false);
                    return refreshTokenRepository.save(existing); // UPDATE
                })
                .orElseGet(() -> {
                    RefreshToken rt = new RefreshToken();
                    rt.setUser(user);
                    rt.setToken(UUID.randomUUID().toString());
                    rt.setExpiryDate(
                            Instant.now().plusSeconds(EXPIRY_SECONDS)
                    );
                    rt.setRevoked(false);
                    return refreshTokenRepository.save(rt); // INSERT
                });
    }


    public RefreshToken verifyAndRotate(String token) {

        RefreshToken refreshToken = refreshTokenRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid refresh token"));

        if (refreshToken.isRevoked()) {
            throw new RuntimeException("Refresh token reuse detected");
        }

        if (refreshToken.getExpiryDate().isBefore(Instant.now())) {
            throw new RuntimeException("Refresh token expired");
        }

        refreshToken.setRevoked(true);
        refreshTokenRepository.save(refreshToken);

        return refreshToken;
    }

    public void deleteByUser(User user) {
        refreshTokenRepository.findByUser(user)
                .ifPresent(refreshTokenRepository::delete);
    }
}

