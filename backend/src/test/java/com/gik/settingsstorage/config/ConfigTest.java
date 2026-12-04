package com.gik.settingsstorage.config;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConfigTest {

    private final PasswordEncoder passwordEncoder = new Config().passwordEncoder();

    @Test
    void encodesWithDelegatingPrefixAndMatches() {
        String encoded = passwordEncoder.encode("secret");

        assertNotEquals("secret", encoded);
        assertTrue(encoded.startsWith("{bcrypt}"));
        assertTrue(passwordEncoder.matches("secret", encoded));
        assertFalse(passwordEncoder.matches("wrong", encoded));
    }

    @Test
    void supportsNoopEncodedPasswords() {
        assertTrue(passwordEncoder.matches("secret", "{noop}secret"));
        assertFalse(passwordEncoder.matches("secret", "{noop}other"));
    }
}
