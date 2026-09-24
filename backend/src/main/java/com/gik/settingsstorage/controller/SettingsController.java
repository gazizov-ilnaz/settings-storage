package com.gik.settingsstorage.controller;

import com.gik.settingsstorage.controller.dto.SettingSaveDto;
import com.gik.settingsstorage.controller.dto.SettingUpdateDto;
import com.gik.settingsstorage.entity.Setting;
import com.gik.settingsstorage.service.setting.SettingService;
import jakarta.validation.Valid;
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
    public ResponseEntity<List<Setting>> getAllSettingsByApplicationId(@PathVariable int applicationId) {
        List<Setting> settings = settingServiceInterface.getAllSettings(applicationId);
        return ResponseEntity.ok(settings);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Setting> getSetting(@PathVariable int id) {
        Setting setting = settingServiceInterface.getSetting(id);
        return ResponseEntity.ok(setting);
    }

    @PostMapping()
    public ResponseEntity<Void> saveSetting(@Valid @RequestBody SettingSaveDto setting) {
        settingServiceInterface.saveSetting(setting);
        return ResponseEntity.noContent().build();
    }

    @PutMapping()
    public ResponseEntity<Void> updateSetting(@Valid @RequestBody SettingUpdateDto setting) {
        settingServiceInterface.updateSetting(setting);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSetting(@PathVariable int id) {
        settingServiceInterface.deleteSetting(id);
        return ResponseEntity.noContent().build();
    }
}
