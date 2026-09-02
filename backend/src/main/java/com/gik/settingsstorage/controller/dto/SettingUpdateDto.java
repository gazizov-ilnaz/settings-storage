package com.gik.settingsstorage.controller.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SettingUpdateDto {
    private int id;
    private String name;
    private String value;
}

