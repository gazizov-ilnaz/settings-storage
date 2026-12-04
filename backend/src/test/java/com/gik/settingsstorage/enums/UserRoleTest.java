package com.gik.settingsstorage.enums;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UserRoleTest {

    @Test
    void buildsSpringRoleAuthority() {
        assertEquals("ROLE_USER", UserRole.USER.toAuthority().getAuthority());
        assertEquals("ROLE_ADMIN", UserRole.ADMIN.toAuthority().getAuthority());
    }
}
