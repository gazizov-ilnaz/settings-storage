package com.gik.settingsstorage.service.setting;

import com.gik.settingsstorage.controller.dto.SettingSaveDto;
import com.gik.settingsstorage.controller.dto.SettingUpdateDto;
import com.gik.settingsstorage.entity.Account;
import com.gik.settingsstorage.entity.Application;
import com.gik.settingsstorage.entity.Setting;
import com.gik.settingsstorage.enums.UserRole;
import com.gik.settingsstorage.repository.SettingsRepository;
import com.gik.settingsstorage.service.account.AccountService;
import com.gik.settingsstorage.service.application.ApplicationService;
import com.gik.settingsstorage.support.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SettingServiceImpTest {

    @Mock
    private SettingsRepository settingsRepository;

    @Mock
    private ApplicationService applicationService;

    @Mock
    private AccountService accountService;

    private SettingServiceImp service;

    @BeforeEach
    void setUp() {
        service = new SettingServiceImp(settingsRepository, applicationService, accountService);
    }

    private Application application() {
        Account account = TestDataFactory.account(1, "john", UserRole.USER);
        return TestDataFactory.application(1, "App", TestDataFactory.user(account, "John", "Doe"));
    }

    @Test
    void getAllSettingsReturnsSettingsOfApplication() {
        Application application = application();
        List<Setting> settings = List.of(
                TestDataFactory.setting(1, "theme", "dark", application),
                TestDataFactory.setting(2, "locale", "en", application)
        );

        when(applicationService.getApplication(1)).thenReturn(application);
        when(settingsRepository.findAllByApplication_IdAndActiveTrue(1)).thenReturn(settings);

        assertEquals(settings, service.getAllSettings(1));
    }

    @Test
    void getSettingReturnsOwnedSetting() {
        Setting setting = TestDataFactory.setting(1, "theme", "dark", application());
        when(settingsRepository.findByIdAndActiveTrue(1)).thenReturn(Optional.of(setting));

        assertSame(setting, service.getSetting(1));
        verify(accountService).isModifiableForCurrentAccountOnly(
                1,
                "Setting does not belong to current user"
        );
    }

    @Test
    void getSettingThrowsWhenMissing() {
        when(settingsRepository.findByIdAndActiveTrue(99)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> service.getSetting(99));
    }

    @Test
    void getSettingRejectsForeignSetting() {
        Setting setting = TestDataFactory.setting(1, "theme", "dark", application());
        when(settingsRepository.findByIdAndActiveTrue(1)).thenReturn(Optional.of(setting));
        doThrow(new AccessDeniedException("Setting does not belong to current user"))
                .when(accountService)
                .isModifiableForCurrentAccountOnly(1, "Setting does not belong to current user");

        assertThrows(AccessDeniedException.class, () -> service.getSetting(1));
    }

    @Test
    void saveSettingStoresNameValueAndApplication() {
        Application application = application();
        when(applicationService.getApplication(1)).thenReturn(application);

        service.saveSetting(new SettingSaveDto(1, "theme", "dark"));

        ArgumentCaptor<Setting> captor = ArgumentCaptor.forClass(Setting.class);
        verify(settingsRepository).save(captor.capture());
        assertEquals("theme", captor.getValue().getName());
        assertEquals("dark", captor.getValue().getValue());
        assertSame(application, captor.getValue().getApplication());
    }

    @Test
    void updateSettingChangesNameAndValue() {
        Setting setting = TestDataFactory.setting(1, "theme", "dark", application());
        when(settingsRepository.findByIdAndActiveTrue(1)).thenReturn(Optional.of(setting));

        service.updateSetting(new SettingUpdateDto(1, "locale", "en"));

        assertEquals("locale", setting.getName());
        assertEquals("en", setting.getValue());
        verify(settingsRepository).save(setting);
    }

    @Test
    void deleteSettingMarksItInactive() {
        Setting setting = TestDataFactory.setting(1, "theme", "dark", application());
        when(settingsRepository.findByIdAndActiveTrue(1)).thenReturn(Optional.of(setting));

        service.deleteSetting(1);

        assertFalse(setting.isActive());
        verify(settingsRepository).save(setting);
        verify(settingsRepository, never()).delete(any(Setting.class));
    }

    @Test
    void deleteSettingRejectsForeignSetting() {
        Setting setting = TestDataFactory.setting(1, "theme", "dark", application());
        when(settingsRepository.findByIdAndActiveTrue(1)).thenReturn(Optional.of(setting));
        doThrow(new AccessDeniedException("Setting does not belong to current user"))
                .when(accountService)
                .isModifiableForCurrentAccountOnly(1, "Setting does not belong to current user");

        assertThrows(AccessDeniedException.class, () -> service.deleteSetting(1));

        verify(settingsRepository, never()).save(any(Setting.class));
    }
}
