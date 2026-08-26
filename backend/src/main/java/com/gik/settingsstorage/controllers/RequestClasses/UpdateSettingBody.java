package com.gik.settingsstorage.controllers.RequestClasses;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UpdateSettingBody {
    private int id;
    private String name;
    private String value;
}

