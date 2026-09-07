package com.gik.settingsstorage.service.setting;

import com.gik.settingsstorage.controller.dto.SettingSaveDto;
import com.gik.settingsstorage.controller.dto.SettingUpdateDto;
import com.gik.settingsstorage.entity.Application;
import com.gik.settingsstorage.entity.Setting;
import com.gik.settingsstorage.repository.SettingsRepository;
import com.gik.settingsstorage.service.application.ApplicationService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SettingServiceImp implements SettingService {
	private final SettingsRepository settingsRepository;
	private final ApplicationService applicationService;

	@Autowired
	public SettingServiceImp(SettingsRepository settingsRepository, ApplicationService applicationService) {
		this.settingsRepository = settingsRepository;
		this.applicationService = applicationService;
	}

	@Override
	public List<Setting> getAllSettings(int applicationId) {
		return settingsRepository.getSettingsByApplicationId(applicationId)
				.orElseThrow(() -> new IllegalArgumentException("Settings not found"));
	}

	@Override
	@Transactional
	public Setting getSetting(int id) {
		return settingsRepository.getSettingById(id)
				.orElseThrow(() -> new IllegalArgumentException("Setting not found"));
	}

	@Override
	@Transactional
	public void saveSetting(SettingSaveDto data) {
		Application application = applicationService.getApplication(data.getApplicationId());
		Setting setting = new Setting(
				data.getName(),
				data.getValue(),
				application
		);
		settingsRepository.save(setting);
	}

	@Override
	@Transactional
	public void updateSetting(SettingUpdateDto data) {
		Setting setting = getSetting(data.getId());
		setting.setName(data.getName());
		setting.setValue(data.getValue());
		settingsRepository.save(setting);
	}

	@Override
	@Transactional
	public void deleteSetting(int id) {
		if (!settingsRepository.existsById(id)) {
			throw new EntityNotFoundException("Settings with id=" + id + " not found.");
		}

		settingsRepository.deleteById(id);
	}
}
