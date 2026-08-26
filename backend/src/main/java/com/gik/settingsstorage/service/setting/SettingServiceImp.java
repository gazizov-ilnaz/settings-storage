package com.gik.settingsstorage.service.setting;

import com.gik.settingsstorage.controllers.RequestClasses.SaveSettingBody;
import com.gik.settingsstorage.controllers.RequestClasses.UpdateSettingBody;
import com.gik.settingsstorage.entities.Application;
import com.gik.settingsstorage.entities.Setting;
import com.gik.settingsstorage.repository.ApplicationRepository;
import com.gik.settingsstorage.repository.SettingsRepository;
import com.gik.settingsstorage.service.application.ApplicationService;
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
	public void saveSetting(SaveSettingBody data) {
		Application application = applicationService.getApplication(data.getApplicationId());
		Setting setting = new Setting();

		setting.setName(data.getName());
		setting.setValue(data.getValue());
		setting.setApplication(application);

		settingsRepository.save(setting);
	}

	@Override
	@Transactional
	public void updateSetting(UpdateSettingBody data) {
		Setting setting = getSetting(data.getId());
		setting.setName(data.getName());
		setting.setValue(data.getValue());
		settingsRepository.save(setting);
	}

	@Override
	@Transactional
	public void deleteSetting(int id) {
		settingsRepository.deleteById(id);
	}
}
