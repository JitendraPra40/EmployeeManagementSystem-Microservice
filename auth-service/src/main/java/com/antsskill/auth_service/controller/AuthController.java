package com.antsskill.auth_service.controller;

import com.antsskill.auth_service.dto.JwtResponseDto;
import com.antsskill.auth_service.dto.RefreshTokenRequest;
import com.antsskill.auth_service.dto.UserDto;
import com.antsskill.auth_service.entity.RefreshToken;
import com.antsskill.auth_service.entity.User;
import com.antsskill.auth_service.jwt.JwtTokenProvider;
import com.antsskill.auth_service.repository.RefreshTokenRepository;
import com.antsskill.auth_service.repository.UserRepository;
import com.antsskill.auth_service.service.RefreshTokenService;
import com.antsskill.auth_service.service.RevokedTokenService;
import com.antsskill.auth_service.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/auth")

public class AuthController {

    private final UserService userService;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final RefreshTokenService refreshTokenService;
    private final UserRepository userRepository;
    private final RevokedTokenService revokedTokenService;
    public AuthController(UserService userService, RefreshTokenRepository refreshTokenRepository, JwtTokenProvider jwtTokenProvider, RefreshTokenService refreshTokenService, UserRepository userRepository, RevokedTokenService revokedTokenService) {
        this.userService = userService;
        this.refreshTokenRepository = refreshTokenRepository;
        this.jwtTokenProvider = jwtTokenProvider;
        this.refreshTokenService = refreshTokenService;
        this.userRepository = userRepository;
        this.revokedTokenService = revokedTokenService;
    }

    @PostMapping("/register")
    public User register(@RequestBody UserDto dto) {
        return userService.register(dto);
    }

    @PostMapping("/login")
    public JwtResponseDto login(@RequestBody UserDto dto) {
        return userService.login(dto);
    }

    @PostMapping("/refresh")
    public ResponseEntity<JwtResponseDto> refresh(@RequestBody @Valid RefreshTokenRequest request) {

        RefreshToken oldToken =
                refreshTokenService.verifyAndRotate(request.getRefreshToken());

        User user = oldToken.getUser();

        Authentication authentication =
                new UsernamePasswordAuthenticationToken(
                        user.getUsername(),
                        null,
                        List.of(new SimpleGrantedAuthority(
                                user.getRole().getAuthority()
                        ))
                );


        String newAccessToken =
                jwtTokenProvider.generateToken(authentication);

        RefreshToken newRefreshToken =
                refreshTokenService.createOrUpdateRefreshToken(user);

        return ResponseEntity.ok(new JwtResponseDto(
                newAccessToken,
                newRefreshToken.getToken()
                )
        );
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request) {

        String header = request.getHeader("Authorization");

        if (header == null || !header.startsWith("Bearer ")) {
            return ResponseEntity.badRequest().body("Token missing");
        }

        String token = header.substring(7);

        String username = jwtTokenProvider.getUsernameFromToken(token);

        User user = userRepository.findByUsername(username)
                .orElseThrow();

        refreshTokenService.deleteByUser(user);   // ❌ Refresh
        revokedTokenService.revoke(token);         // ❌ Access

        return ResponseEntity.ok("Logged out successfully");
    }



}
