package com.gik.settingsstorage.controller.dto;

import com.gik.settingsstorage.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserDto {
    private int id;
    private String login;
    private String email;
    private UserRole role;
    private String firstName;
    private String lastName;
}

