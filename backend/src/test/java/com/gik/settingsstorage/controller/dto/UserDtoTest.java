package com.gik.settingsstorage.controller.dto;

import com.gik.settingsstorage.entity.Account;
import com.gik.settingsstorage.entity.User;
import com.gik.settingsstorage.enums.UserRole;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class UserDtoTest {

    @Test
    void returnsNullForNullUser() {
        assertNull(UserDto.toDto(null));
    }

    @Test
    void mapsUserAndAccountFields() {
        Account account = new Account("john@example.com", "john", "password", UserRole.ADMIN);
        account.setId(7);
        User user = new User("John", "Doe", account);
        user.setId(7);

        UserDto dto = UserDto.toDto(user);

        assertEquals(7, dto.getId());
        assertEquals("john", dto.getLogin());
        assertEquals("john@example.com", dto.getEmail());
        assertEquals(UserRole.ADMIN, dto.getRole());
        assertEquals("John", dto.getFirstName());
        assertEquals("Doe", dto.getLastName());
    }
}
