package com.gik.settingsstorage.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.java.Log;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

@Log
@Component
public class JwtProvider {
    @Value("${spring.com.gik.security.jwt-secret}")
    private String jwtSecret;

    public String generateToken(String login) {
        Date date = Date.from(LocalDate.now().plusMonths(1).atStartOfDay(ZoneId.systemDefault()).toInstant());

        return Jwts.builder()
                .subject(login)
                .issuedAt(new Date())
                .expiration(date)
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