package com.gik.settingsstorage.controller.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserUpdateDto {
    @NotNull(message = "UserId is required")
    private int id;

    @NotBlank(message = "FirstName is required")
    @Size(min = 2, max = 255, message = "FirstName length must be between 2 and 255 characters")
    private String firstName;

    @NotBlank(message = "LastName is required")
    @Size(min = 2, max = 255, message = "LastName length must be between 2 and 255 characters")
    private String lastName;
}

