package com.gik.settingsstorage.repository;

import com.gik.settingsstorage.entity.Account;
import com.gik.settingsstorage.entity.Application;
import com.gik.settingsstorage.entity.Setting;
import com.gik.settingsstorage.entity.User;
import com.gik.settingsstorage.enums.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest(properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:settings_repo_test;DATABASE_TO_LOWER=TRUE;NON_KEYWORDS=VALUE;DB_CLOSE_DELAY=-1"
})
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class SettingsRepositoryTest {

    @Autowired
    private SettingsRepository settingsRepository;

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private UserRepository userRepository;

    private Application application;

    @BeforeEach
    void setUp() {
        Account account = accountRepository.saveAndFlush(
                new Account("john@example.com", "john", "{noop}secret", UserRole.USER));
        User user = new User("John", "Doe", account);
        userRepository.saveAndFlush(user);

        application = new Application();
        application.setName("App");
        application.setUser(user);
        applicationRepository.saveAndFlush(application);
    }

    private Setting saveSetting(String name, String value, boolean active) {
        Setting setting = new Setting(name, value, application);
        setting.setActive(active);
        return settingsRepository.saveAndFlush(setting);
    }

    @Test
    void findByIdAndActiveTrueReturnsOnlyActiveSetting() {
        Setting active = saveSetting("theme", "dark", true);
        Setting inactive = saveSetting("locale", "en", false);

        assertTrue(settingsRepository.findByIdAndActiveTrue(active.getId()).isPresent());
        assertFalse(settingsRepository.findByIdAndActiveTrue(inactive.getId()).isPresent());
        assertFalse(settingsRepository.findByIdAndActiveTrue(999).isPresent());
    }

    @Test
    void findAllByApplicationAndActiveTrueFiltersInactiveSettings() {
        Setting active = saveSetting("theme", "dark", true);
        saveSetting("locale", "en", false);

        List<Setting> settings = settingsRepository.findAllByApplication_IdAndActiveTrue(application.getId());

        assertEquals(1, settings.size());
        assertEquals(active.getId(), settings.get(0).getId());
    }
}
