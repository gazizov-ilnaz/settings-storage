package com.gik.settingsstorage.controller.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserUpdateDto {
    private int id;
    private String firstName;
    private String lastName;
}

