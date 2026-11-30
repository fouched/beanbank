package com.apex.beanbank.security.internal;

import com.apex.beanbank.security.HasPermission;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
class AuthController {

    private final AuthService authService;
    private final JwtProperties jwtProperties;
    private final TokenDenylistService tokenDenylistService;

    AuthController(
            AuthService authService,
            JwtProperties jwtProperties,
            TokenDenylistService tokenDenylistService
    ) {
        this.authService = authService;
        this.jwtProperties = jwtProperties;
        this.tokenDenylistService = tokenDenylistService;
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

    @PostMapping("/logout")
    ResponseEntity<Void> logout(Authentication authentication) {
        if (authentication != null && authentication.getCredentials() instanceof Jwt jwt) {
            tokenDenylistService.revokeToken(jwt.getId());
        }
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/revoke")
    @HasPermission("user.revoke")
    ResponseEntity<Void> revokeUserTokens(@Valid @RequestBody RevokeUserTokensRequest request) {
        authService.revokeUserAccess(request.userId());
        return ResponseEntity.noContent().build();
    }

}
