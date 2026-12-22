package com.shitly.shit.Service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;

import com.shitly.shit.Dto.AuthResult;
import com.shitly.shit.Dto.LoginRequest;
import com.shitly.shit.Dto.RegisterRequest;
import com.shitly.shit.Model.User;
import com.shitly.shit.Security.JwtUtil;

class AuthServiceTests {

    private final AuthenticationManager authenticationManager =
            mock(AuthenticationManager.class);
    private final UserService userService = mock(UserService.class);
    private final RefreshTokenService refreshTokenService =
            mock(RefreshTokenService.class);
    private final JwtUtil jwtUtil = mock(JwtUtil.class);
    private final AuthService authService = new AuthService(
            authenticationManager,
            userService,
            refreshTokenService,
            jwtUtil,
            900000);

    @Test
    void loginAuthenticatesAndIssuesTokens() {
        Authentication authentication = mock(Authentication.class);
        User user = new User();
        user.setEmail("user@example.com");

        when(authenticationManager.authenticate(any())).thenReturn(authentication);
        when(userService.getUserByEmail("user@example.com")).thenReturn(user);
        when(jwtUtil.generateAccessToken("user@example.com", "USER"))
                .thenReturn("access-token");
        when(refreshTokenService.create(user)).thenReturn("refresh-token");

        AuthResult result = authService.login(
                new LoginRequest("user@example.com", "password"));

        assertEquals("access-token", result.accessToken());
        assertEquals("refresh-token", result.refreshToken());
        assertEquals(900, result.expiresIn());
        verify(authenticationManager).authenticate(any());
    }

    @Test
    void registerCreatesUserAndIssuesTokens() {
        User user = new User();
        user.setEmail("new@example.com");

        when(userService.createUser(any(User.class))).thenReturn(user);
        when(jwtUtil.generateAccessToken("new@example.com", "USER"))
                .thenReturn("access-token");
        when(refreshTokenService.create(user)).thenReturn("refresh-token");

        AuthResult result = authService.register(
                new RegisterRequest("New User", "new@example.com", "password123"));

        assertEquals("access-token", result.accessToken());
        assertEquals("refresh-token", result.refreshToken());
    }
}
