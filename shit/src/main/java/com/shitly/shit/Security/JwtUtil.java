package com.shitly.shit.Security;

import java.time.Instant;
import java.util.Date;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;

@Component
public class JwtUtil {

    private final Algorithm algorithm;
    private final String issuer;
    private final long accessExpirationMillis;

    public JwtUtil(
            @Value("${auth.jwt.secret}") String secret,
            @Value("${auth.jwt.issuer}") String issuer,
            @Value("${auth.jwt.access-expiration}") long accessExpirationMillis) {
        this.algorithm = Algorithm.HMAC256(secret);
        this.issuer = issuer;
        this.accessExpirationMillis = accessExpirationMillis;
    }

    public String generateAccessToken(String email, String role) {
        Instant now = Instant.now();
        return JWT.create()
                .withIssuer(issuer)
                .withSubject(email)
                .withClaim("role", role)
                .withIssuedAt(Date.from(now))
                .withExpiresAt(Date.from(now.plusMillis(accessExpirationMillis)))
                .sign(algorithm);
    }

    public String getEmail(String token) {
        return decode(token).getSubject();
    }

    public boolean isValid(String token, String expectedEmail) {
        try {
            DecodedJWT decoded = decode(token);
            return expectedEmail.equals(decoded.getSubject());
        } catch (JWTVerificationException exception) {
            return false;
        }
    }

    private DecodedJWT decode(String token) {
        return JWT.require(algorithm)
                .withIssuer(issuer)
                .build()
                .verify(token);
    }
}
