package com.gik.settingsstorage.controllers.RequestClasses;

import com.gik.settingsstorage.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserDTO {
    private int id;
    private String login;
    private String email;
    private UserRole role;
    private String firstName;
    private String lastName;
}

