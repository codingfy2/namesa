package com.namesa.controllers;

import com.namesa.domain.access.user.dto.LoginRequest;
import com.namesa.domain.access.user.dto.UserResponse;
import com.namesa.services.SessionTokenService;
import com.namesa.services.UserService;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final SessionTokenService tokens;
    private final UserService users;

    public AuthController(SessionTokenService tokens, UserService users) {
        this.tokens = tokens;
        this.users = users;
    }

    @PostMapping("/login")
    public ResponseEntity<Void> login(@RequestBody LoginRequest request, HttpServletRequest servletRequest) {
        String token = tokens.login(request);
        ResponseCookie cookie = ResponseCookie.from(SessionTokenService.COOKIE_NAME, token)
            .httpOnly(true)
            .secure(servletRequest.isSecure())
            .sameSite("Strict")
            .path("/")
            .maxAge(Duration.ofSeconds(SessionTokenService.EXPIRATION_SECONDS))
            .build();
        return ResponseEntity.noContent().header(HttpHeaders.SET_COOKIE, cookie.toString()).build();
    }

    @GetMapping("/csrf")
    public Map<String, String> csrf(HttpServletRequest request) {
        CsrfToken csrfToken = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
        return Map.of("token", csrfToken.getToken());
    }

    @GetMapping("/me")
    public UserResponse me(Authentication authentication) {
        return users.get((UUID) authentication.getPrincipal());
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
        @CookieValue(value = SessionTokenService.COOKIE_NAME, required = false) String token,
        HttpServletRequest servletRequest
    ) {
        tokens.logout(token);
        ResponseCookie cookie = ResponseCookie.from(SessionTokenService.COOKIE_NAME, "")
            .httpOnly(true)
            .secure(servletRequest.isSecure())
            .sameSite("Strict")
            .path("/")
            .maxAge(Duration.ZERO)
            .build();
        return ResponseEntity.noContent().header(HttpHeaders.SET_COOKIE, cookie.toString()).build();
    }
}
