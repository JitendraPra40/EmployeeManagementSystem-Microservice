package com.antsskill.auth_service.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "revoked_tokens")
public class RevokedToken {

    @Id
    @Column(length = 512, nullable = false)
    private String token;

    @Column(nullable = false)
    private Instant revokedAt;

    protected RevokedToken() {
        // JPA only
    }

    public RevokedToken(String token) {
        this.token = token;
        this.revokedAt = Instant.now();
    }
}

