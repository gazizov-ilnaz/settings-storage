package com.gik.settingsstorage.controller.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SettingSaveDto {
    private int applicationId;
    private String name;
    private String value;
}

