package com.gik.settingsstorage.controller.dto;

import com.gik.settingsstorage.enums.UserRole;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AccountUpdateDto {
    @NotNull(message = "Id is required")
    private int id;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid Email")
    private String email;

    @NotBlank(message = "Login is required")
    @Size(min = 2, max = 255, message = "Login length must be between 2 and 255 characters")
    private String login;

    @NotBlank(message = "Password is required")
    @Size(min = 2, max = 255, message = "Password must be between 2 and 255 characters")
    private String password;

    @NotBlank(message = "Role is required")
    private UserRole role;
}