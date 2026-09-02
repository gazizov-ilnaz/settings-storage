package com.gik.settingsstorage.service.setting;

import com.gik.settingsstorage.controller.dto.SettingSaveDto;
import com.gik.settingsstorage.controller.dto.SettingUpdateDto;
import com.gik.settingsstorage.entity.Setting;

import java.util.List;

public interface SettingService {
    List<Setting> getAllSettings(int applicationId);

    Setting getSetting(int id);

    void saveSetting(SettingSaveDto setting);

    void updateSetting(SettingUpdateDto setting);

    void deleteSetting(int id);
}
