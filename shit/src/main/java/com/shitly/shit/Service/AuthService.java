package com.shitly.shit.Service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shitly.shit.Dto.AuthResult;
import com.shitly.shit.Dto.LoginRequest;
import com.shitly.shit.Dto.RegisterRequest;
import com.shitly.shit.Model.User;
import com.shitly.shit.Security.JwtUtil;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserService userService;
    private final RefreshTokenService refreshTokenService;
    private final JwtUtil jwtUtil;
    private final long accessExpirationMillis;

    public AuthService(
            AuthenticationManager authenticationManager,
            UserService userService,
            RefreshTokenService refreshTokenService,
            JwtUtil jwtUtil,
            @Value("${auth.jwt.access-expiration}") long accessExpirationMillis) {
        this.authenticationManager = authenticationManager;
        this.userService = userService;
        this.refreshTokenService = refreshTokenService;
        this.jwtUtil = jwtUtil;
        this.accessExpirationMillis = accessExpirationMillis;
    }

    public AuthResult register(RegisterRequest request) {
        User user = new User();
        user.setName(request.name());
        user.setEmail(request.email());
        user.setPassword(request.password());
        return issue(userService.createUser(user));
    }

    public AuthResult login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.email().toLowerCase(), request.password()));
        return issue(userService.getUserByEmail(request.email().toLowerCase()));
    }

    @Transactional
    public AuthResult refresh(String rawRefreshToken) {
        User user = refreshTokenService.rotate(rawRefreshToken);
        return issue(user);
    }

    public void logout(String rawRefreshToken) {
        refreshTokenService.revoke(rawRefreshToken);
    }

    private AuthResult issue(User user) {
        String accessToken = jwtUtil.generateAccessToken(
                user.getEmail(), user.getRole().name());
        String refreshToken = refreshTokenService.create(user);
        return new AuthResult(accessToken, refreshToken, accessExpirationMillis / 1000);
    }
}
