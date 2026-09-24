package com.gik.settingsstorage.service.setting;

import com.gik.settingsstorage.controller.dto.SettingSaveDto;
import com.gik.settingsstorage.controller.dto.SettingUpdateDto;
import com.gik.settingsstorage.entity.Application;
import com.gik.settingsstorage.entity.Setting;
import com.gik.settingsstorage.repository.SettingsRepository;
import com.gik.settingsstorage.service.account.AccountService;
import com.gik.settingsstorage.service.application.ApplicationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SettingServiceImp implements SettingService {
	private final SettingsRepository settingsRepository;
	private final ApplicationService applicationService;
	private final AccountService accountService;

	@Autowired
	public SettingServiceImp(
			SettingsRepository settingsRepository,
			ApplicationService applicationService,
			AccountService accountService
	) {
		this.settingsRepository = settingsRepository;
		this.applicationService = applicationService;
		this.accountService = accountService;
	}

	@Override
	@Transactional
	public List<Setting> getAllSettings(int applicationId) {
		Application application = applicationService.getApplication(applicationId);
		return settingsRepository.findAllByApplication_IdAndActiveTrue(application.getId());
	}

	@Override
	@Transactional
	public Setting getSetting(int id) {
		Setting setting = settingsRepository.findByIdAndActiveTrue(id)
				.orElseThrow(() -> new IllegalArgumentException("Setting not found"));

		accountService.isModifiableForCurrentAccountOnly(
				setting.getApplication().getUser().getId(),
				"Setting does not belong to current user"
		);

		return setting;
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
		Setting setting = getSetting(id);
		setting.setActive(false);
		settingsRepository.save(setting);
	}
}