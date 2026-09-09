package com.gik.settingsstorage.controller.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ApplicationUpdateDto {
    @NotNull(message = "Id is required")
    private int id;

    @NotBlank(message = "Application name is required")
    @Size(min = 2, max = 255, message = "Application name length must be between 2 and 255 characters")
    private String name;
}

