package com.gik.settingsstorage.controller.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SettingSaveDto {
    @NotNull(message = "ApplicationId is required")
    private int applicationId;

    @NotBlank(message = "Setting name is required")
    @Size(min = 2, max = 255, message = "Setting name length must be between 2 and 255 characters")
    private String name;

    @NotBlank(message = "Setting name is required")
    @Size(min = 2, max = 255, message = "Setting value length must be between 2 and 255 characters")
    private String value;
}

