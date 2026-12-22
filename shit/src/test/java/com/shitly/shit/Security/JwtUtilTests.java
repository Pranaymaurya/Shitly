package com.shitly.shit.Security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class JwtUtilTests {

    private final JwtUtil jwtUtil = new JwtUtil(
            "test-secret-key-that-is-at-least-32-bytes-long",
            "test-issuer",
            900000);

    @Test
    void generatesAndVerifiesAccessToken() {
        String token = jwtUtil.generateAccessToken("user@example.com", "USER");

        assertEquals("user@example.com", jwtUtil.getEmail(token));
        assertTrue(jwtUtil.isValid(token, "user@example.com"));
        assertFalse(jwtUtil.isValid(token, "another@example.com"));
    }

    @Test
    void rejectsMalformedToken() {
        assertFalse(jwtUtil.isValid("not-a-jwt", "user@example.com"));
    }
}
