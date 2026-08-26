package com.gik.settingsstorage.controllers.RequestClasses;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SaveSettingBody {
    private int applicationId;
    private String name;
    private String value;
}

