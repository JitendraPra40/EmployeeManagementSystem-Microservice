package com.antsskill.auth_service.repository;

import com.antsskill.auth_service.entity.RevokedToken;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RevokedTokenRepository
        extends JpaRepository<RevokedToken, String> {
}
