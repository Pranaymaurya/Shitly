package com.shitly.shit.Service;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.shitly.shit.Model.RefreshToken;
import com.shitly.shit.Model.User;
import com.shitly.shit.Repository.RefreshTokenRepo;

class RefreshTokenServiceTests {

    private final RefreshTokenRepo refreshTokenRepo = mock(RefreshTokenRepo.class);
    private final RefreshTokenService service =
            new RefreshTokenService(refreshTokenRepo, 604800000);

    @Test
    void rotatesAValidRefreshToken() {
        User user = new User();
        RefreshToken saved = new RefreshToken();
        saved.setUser(user);
        when(refreshTokenRepo.save(any(RefreshToken.class))).thenAnswer(invocation -> {
            RefreshToken token = invocation.getArgument(0);
            saved.setTokenHash(token.getTokenHash());
            saved.setExpiresAt(token.getExpiresAt());
            return token;
        });
        when(refreshTokenRepo.findByTokenHash(any())).thenAnswer(
                invocation -> Optional.of(saved));

        String rawToken = service.create(user);

        assertSame(user, service.rotate(rawToken));
        assertTrue(saved.isRevoked());
    }
}
