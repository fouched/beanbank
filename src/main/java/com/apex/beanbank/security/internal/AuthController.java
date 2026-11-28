package com.apex.beanbank.security.internal;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
class AuthController {

    private final AuthService authService;
    private final JwtProperties jwtProperties;

    AuthController(AuthService authService, JwtProperties jwtProperties) {
        this.authService = authService;
        this.jwtProperties = jwtProperties;
    }

    @PostMapping("/register")
    ResponseEntity<AuthTokenResponse> register(@Valid @RequestBody RegisterRequest request) {
        String token = authService.register(request);
        AuthTokenResponse response = AuthTokenResponse.bearer(
                token,
                jwtProperties.accessTokenTtl().toSeconds()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    ResponseEntity<AuthTokenResponse> login(@Valid @RequestBody LoginRequest request) {
        String token = authService.login(request);
        AuthTokenResponse response = AuthTokenResponse.bearer(
                token,
                jwtProperties.accessTokenTtl().toSeconds()
        );
        return ResponseEntity.ok(response);
    }
}
