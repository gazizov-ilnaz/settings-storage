package com.gik.settingsstorage.repository;

import com.gik.settingsstorage.entity.Account;
import com.gik.settingsstorage.entity.Application;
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
        "spring.datasource.url=jdbc:h2:mem:application_repo_test;DATABASE_TO_LOWER=TRUE;NON_KEYWORDS=VALUE;DB_CLOSE_DELAY=-1"
})
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ApplicationRepositoryTest {

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private UserRepository userRepository;

    private User user;

    @BeforeEach
    void setUp() {
        Account account = accountRepository.saveAndFlush(
                new Account("john@example.com", "john", "{noop}secret", UserRole.USER));
        user = new User("John", "Doe", account);
        userRepository.saveAndFlush(user);
    }

    private Application saveApplication(String name, boolean active) {
        Application application = new Application();
        application.setName(name);
        application.setUser(user);
        application.setActive(active);
        return applicationRepository.saveAndFlush(application);
    }

    @Test
    void findByIdAndActiveTrueReturnsOnlyActiveApplication() {
        Application active = saveApplication("Active", true);
        Application inactive = saveApplication("Inactive", false);

        assertTrue(applicationRepository.findByIdAndActiveTrue(active.getId()).isPresent());
        assertFalse(applicationRepository.findByIdAndActiveTrue(inactive.getId()).isPresent());
        assertFalse(applicationRepository.findByIdAndActiveTrue(999).isPresent());
    }

    @Test
    void findAllByUserAndActiveTrueFiltersInactiveApplications() {
        Application active = saveApplication("Active", true);
        saveApplication("Inactive", false);

        List<Application> applications = applicationRepository.findAllByUser_IdAndActiveTrue(user.getId());

        assertEquals(1, applications.size());
        assertEquals(active.getId(), applications.get(0).getId());
    }
}
