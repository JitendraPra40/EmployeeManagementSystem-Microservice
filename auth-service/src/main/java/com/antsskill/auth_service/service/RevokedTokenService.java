package com.antsskill.auth_service.service;

import com.antsskill.auth_service.entity.RevokedToken;
import com.antsskill.auth_service.repository.RevokedTokenRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class RevokedTokenService {

    private final RevokedTokenRepository repository;

    public RevokedTokenService(RevokedTokenRepository repository) {
        this.repository = repository;
    }

    public void revoke(String token) {
        if (token == null || token.isBlank()) {
            return; // or throw exception
        }

        repository.save(new RevokedToken(token)); // ✅ token assigned
    }

    public boolean isRevoked(String token) {
        return repository.existsById(token);
    }
}

