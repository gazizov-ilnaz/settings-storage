package com.gik.settingsstorage.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.java.Log;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Log
@Component
public class JwtProvider {
    private static final long EXPIRATION_MILLIS = 30L * 24 * 60 * 60 * 1000;

    @Value("${spring.com.gik.security.jwt-secret}")
    private String jwtSecret;

    public String generateToken(String login) {
        Date expiration = new Date(System.currentTimeMillis() + EXPIRATION_MILLIS);

        return Jwts.builder()
                .subject(login)
                .issuedAt(new Date())
                .expiration(expiration)
                .signWith(getSecretKey())
                .compact();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                    .verifyWith(getSecretKey()) // Replaces setSigningKey()
                    .build()
                    .parseSignedClaims(token); // Replaces parseClaimsJws()

            return true;
        } catch (Exception e) {
            log.severe("Invalid Token");
        }

        return false;
    }

    public String getLoginFromToken(String token) {
        return Jwts.parser()
                .verifyWith(getSecretKey()) // Replaces setSigningKey()
                .build()
                .parseSignedClaims(token) // Replaces parseClaimsJws()
                .getPayload()
                .getSubject();
    }

    private SecretKey getSecretKey() {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(this.jwtSecret));
    }
}