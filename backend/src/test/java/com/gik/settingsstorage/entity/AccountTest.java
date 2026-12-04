package com.gik.settingsstorage.entity;

import com.gik.settingsstorage.enums.UserRole;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AccountTest {

    @Test
    void usesLoginAsUsername() {
        Account account = new Account("john@example.com", "john", "password", UserRole.USER);

        assertEquals("john", account.getUsername());
    }

    @Test
    void isEnabledReflectsActiveFlag() {
        Account account = new Account("john@example.com", "john", "password", UserRole.USER);

        assertTrue(account.isEnabled());

        account.setActive(false);

        assertFalse(account.isEnabled());
    }

    @Test
    void exposesRoleAuthority() {
        Account user = new Account("john@example.com", "john", "password", UserRole.USER);
        Account admin = new Account("admin@example.com", "admin", "password", UserRole.ADMIN);

        assertTrue(user.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_USER")));
        assertTrue(admin.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN")));
    }
}
