package com.gik.settingsstorage.service.setting;

import com.gik.settingsstorage.controllers.RequestClasses.SaveSettingBody;
import com.gik.settingsstorage.controllers.RequestClasses.UpdateSettingBody;
import com.gik.settingsstorage.entities.Setting;

import java.util.List;

public interface SettingService {
    List<Setting> getAllSettings(int applicationId);

    Setting getSetting(int id);

    void saveSetting(SaveSettingBody setting);

    void updateSetting(UpdateSettingBody setting);

    void deleteSetting(int id);
}
