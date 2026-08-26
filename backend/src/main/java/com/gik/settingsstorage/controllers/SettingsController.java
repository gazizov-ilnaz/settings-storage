package com.gik.settingsstorage.controllers;

import com.gik.settingsstorage.controllers.RequestClasses.SaveSettingBody;
import com.gik.settingsstorage.controllers.RequestClasses.UpdateSettingBody;
import com.gik.settingsstorage.entities.Setting;
import com.gik.settingsstorage.service.setting.SettingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/settings")
public class SettingsController {
    private final SettingService settingServiceInterface;

    @Autowired
    public SettingsController(SettingService settingServiceInterface) {
        this.settingServiceInterface = settingServiceInterface;
    }

    @GetMapping("/all/{applicationId}")
    public ResponseEntity<List<Setting>> getAllSettingsBuApplicationId(@PathVariable int applicationId) {
        List<Setting> settings = settingServiceInterface.getAllSettings(applicationId);
        return ResponseEntity.ok(settings);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Setting> getSetting(@PathVariable int id) {
        Setting setting = settingServiceInterface.getSetting(id);
        return ResponseEntity.ok(setting);
    }

    @PostMapping()
    public ResponseEntity saveSetting(@RequestBody SaveSettingBody setting) {
        settingServiceInterface.saveSetting(setting);
        return ResponseEntity.ok().build();
    }

    @PutMapping()
    public ResponseEntity updateSetting(@RequestBody UpdateSettingBody setting) {
        settingServiceInterface.updateSetting(setting);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity deleteSetting(@PathVariable int id) {
        settingServiceInterface.deleteSetting(id);
        return ResponseEntity.ok().build();
    }
}
