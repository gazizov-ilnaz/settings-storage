package com.gik.settingsstorage.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.WeakKeyException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtProviderTest {

    private static final String SECRET = Base64.getEncoder()
            .encodeToString("0123456789abcdef0123456789abcdef".getBytes(StandardCharsets.UTF_8));

    private JwtProvider jwtProvider;
    private SecretKey secretKey;

    @BeforeEach
    void setUp() {
        jwtProvider = new JwtProvider(SECRET);
        secretKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(SECRET));
    }

    @Test
    void generatesTokenWithLoginAsSubject() {
        String token = jwtProvider.generateToken("john");

        assertEquals("john", jwtProvider.getLoginFromToken(token));
    }

    @Test
    void validatesGeneratedToken() {
        String token = jwtProvider.generateToken("john");

        assertTrue(jwtProvider.validateToken(token));
    }

    @Test
    void rejectsGarbageToken() {
        assertFalse(jwtProvider.validateToken("not-a-jwt"));
    }

    @Test
    void rejectsTokenSignedWithAnotherKey() {
        SecretKey otherKey = Keys.hmacShaKeyFor(
                Decoders.BASE64.decode(Base64.getEncoder()
                        .encodeToString("another-secret-another-secret-32".getBytes(StandardCharsets.UTF_8)))
        );
        String token = Jwts.builder()
                .subject("john")
                .signWith(otherKey)
                .compact();

        assertFalse(jwtProvider.validateToken(token));
    }

    @Test
    void rejectsExpiredToken() {
        String token = Jwts.builder()
                .subject("john")
                .issuedAt(new Date(System.currentTimeMillis() - 120_000))
                .expiration(new Date(System.currentTimeMillis() - 60_000))
                .signWith(secretKey)
                .compact();

        assertFalse(jwtProvider.validateToken(token));
    }

    @Test
    void tokenLivesForThirtyDays() {
        String token = jwtProvider.generateToken("john");

        Claims claims = Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        long lifetime = claims.getExpiration().getTime() - claims.getIssuedAt().getTime();
        long thirtyDays = 30L * 24 * 60 * 60 * 1000;

        assertTrue(lifetime <= thirtyDays);
        assertTrue(lifetime > thirtyDays - 10_000);
    }

    @Test
    void getLoginFromTokenThrowsForInvalidToken() {
        assertThrows(JwtException.class, () -> jwtProvider.getLoginFromToken("not-a-jwt"));
    }

    @Test
    void rejectsTooShortSecret() {
        String shortSecret = Base64.getEncoder()
                .encodeToString("short".getBytes(StandardCharsets.UTF_8));

        assertThrows(WeakKeyException.class, () -> new JwtProvider(shortSecret));
    }
}
