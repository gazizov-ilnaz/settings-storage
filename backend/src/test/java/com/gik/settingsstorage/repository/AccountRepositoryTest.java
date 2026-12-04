package com.gik.settingsstorage.repository;

import com.gik.settingsstorage.entity.Account;
import com.gik.settingsstorage.enums.UserRole;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest(properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:settings_storage_repo_test;DATABASE_TO_LOWER=TRUE;NON_KEYWORDS=VALUE;DB_CLOSE_DELAY=-1"
})
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class AccountRepositoryTest {

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private Account saveAccount(String email, String login, UserRole role) {
        return accountRepository.saveAndFlush(new Account(email, login, "{noop}secret", role));
    }

    @Test
    void findsAccountByLoginIgnoringCase() {
        saveAccount("john@example.com", "john", UserRole.USER);

        assertTrue(accountRepository.findAccountByLoginIgnoreCase("JOHN").isPresent());
        assertTrue(accountRepository.findAccountByLoginIgnoreCase("john").isPresent());
        assertFalse(accountRepository.findAccountByLoginIgnoreCase("jane").isPresent());
    }

    @Test
    void checksLoginAndEmailExistenceIgnoringCase() {
        saveAccount("john@example.com", "john", UserRole.USER);

        assertTrue(accountRepository.existsAccountByLoginIgnoreCase("JOHN"));
        assertTrue(accountRepository.existsAccountByEmailIgnoreCase("JOHN@EXAMPLE.COM"));
        assertFalse(accountRepository.existsAccountByLoginIgnoreCase("jane"));
        assertFalse(accountRepository.existsAccountByEmailIgnoreCase("jane@example.com"));
    }

    @Test
    void storesRoleAsOrdinalInteger() {
        Account account = saveAccount("admin@example.com", "admin", UserRole.ADMIN);

        Integer role = jdbcTemplate.queryForObject(
                "SELECT role FROM accounts WHERE id = ?",
                Integer.class,
                account.getId()
        );

        assertEquals(1, role);
    }

    @Test
    void storesActiveFlag() {
        Account account = saveAccount("john@example.com", "john", UserRole.USER);

        Boolean active = jdbcTemplate.queryForObject(
                "SELECT active FROM accounts WHERE id = ?",
                Boolean.class,
                account.getId()
        );

        assertEquals(Boolean.TRUE, active);
    }
}
