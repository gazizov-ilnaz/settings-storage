package com.gik.settingsstorage.repository;

import com.gik.settingsstorage.entity.Account;
import com.gik.settingsstorage.entity.User;
import com.gik.settingsstorage.enums.UserRole;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest(properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:user_repo_test;DATABASE_TO_LOWER=TRUE;NON_KEYWORDS=VALUE;DB_CLOSE_DELAY=-1"
})
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AccountRepository accountRepository;

    private User saveUser(String login, String firstName, String lastName, boolean active) {
        Account account = new Account(login + "@example.com", login, "{noop}secret", UserRole.USER);
        account.setActive(active);
        account = accountRepository.saveAndFlush(account);

        User user = new User(firstName, lastName, account);
        return userRepository.saveAndFlush(user);
    }

    @Test
    void findsUserByFirstName() {
        saveUser("john", "John", "Doe", true);
        saveUser("jane", "Jane", "Roe", true);

        assertTrue(userRepository.findUserByFirstName("John").isPresent());
        assertEquals("Doe", userRepository.findUserByFirstName("John").orElseThrow().getLastName());
        assertTrue(userRepository.findUserByFirstName("Nobody").isEmpty());
    }

    @Test
    void findAllByAccountActiveFiltersInactiveAccounts() {
        User active = saveUser("john", "John", "Doe", true);
        saveUser("jane", "Jane", "Roe", false);

        List<User> users = userRepository.findAllByAccount_Active(true);

        assertEquals(1, users.size());
        assertEquals(active.getId(), users.get(0).getId());
    }
}
