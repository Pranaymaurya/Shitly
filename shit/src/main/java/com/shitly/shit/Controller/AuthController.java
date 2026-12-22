package com.shitly.shit.Controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.shitly.shit.Dto.AuthResponse;
import com.shitly.shit.Dto.AuthResult;
import com.shitly.shit.Dto.LoginRequest;
import com.shitly.shit.Dto.RegisterRequest;
import com.shitly.shit.Security.UserPrincipal;
import com.shitly.shit.Service.AuthService;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final String REFRESH_COOKIE = "refresh_token";

    private final AuthService authService;
    private final long refreshExpirationMillis;
    private final boolean cookieSecure;

    public AuthController(
            AuthService authService,
            @Value("${auth.refresh-expiration}") long refreshExpirationMillis,
            @Value("${auth.cookie.secure}") boolean cookieSecure) {
        this.authService = authService;
        this.refreshExpirationMillis = refreshExpirationMillis;
        this.cookieSecure = cookieSecure;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(
            @Valid @RequestBody RegisterRequest request,
            HttpServletResponse response) {
        return response(authService.register(request), response, HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletResponse response) {
        return response(authService.login(request), response, HttpStatus.OK);
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(
            @CookieValue(name = REFRESH_COOKIE, required = false) String refreshToken,
            HttpServletResponse response) {
        if (refreshToken == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return response(authService.refresh(refreshToken), response, HttpStatus.OK);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @CookieValue(name = REFRESH_COOKIE, required = false) String refreshToken,
            HttpServletResponse response) {
        if (refreshToken != null) {
            authService.logout(refreshToken);
        }
        response.addHeader(HttpHeaders.SET_COOKIE, refreshCookie("", 0).toString());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    public ResponseEntity<String> me(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(principal.getUsername());
    }

    private ResponseEntity<AuthResponse> response(
            AuthResult result,
            HttpServletResponse servletResponse,
            HttpStatus status) {
        servletResponse.addHeader(
                HttpHeaders.SET_COOKIE,
                refreshCookie(result.refreshToken(), refreshExpirationMillis / 1000).toString());
        AuthResponse body = new AuthResponse(
                result.accessToken(), "Bearer", result.expiresIn());
        return ResponseEntity.status(status).body(body);
    }

    private ResponseCookie refreshCookie(String value, long maxAgeSeconds) {
        return ResponseCookie.from(REFRESH_COOKIE, value)
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite("Strict")
                .path("/api/auth")
                .maxAge(maxAgeSeconds)
                .build();
    }
}
