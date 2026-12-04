package com.gik.settingsstorage.service.account;

import com.gik.settingsstorage.controller.dto.AccountLoginDto;
import com.gik.settingsstorage.controller.dto.AccountRegisterDto;
import com.gik.settingsstorage.controller.dto.AccountUpdateDto;
import com.gik.settingsstorage.controller.dto.TokenDto;
import com.gik.settingsstorage.entity.Account;
import com.gik.settingsstorage.entity.User;
import com.gik.settingsstorage.enums.UserRole;
import com.gik.settingsstorage.exception.DuplicateAccountException;
import com.gik.settingsstorage.exception.InvalidCredentialsException;
import com.gik.settingsstorage.repository.AccountRepository;
import com.gik.settingsstorage.repository.UserRepository;
import com.gik.settingsstorage.security.JwtProvider;
import com.gik.settingsstorage.support.SecurityTestUtils;
import com.gik.settingsstorage.support.TestDataFactory;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountServiceImpTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private JwtProvider jwtProvider;

    @Mock
    private PasswordEncoder passwordEncoder;

    private AccountServiceImp service;

    @BeforeEach
    void setUp() {
        service = new AccountServiceImp(accountRepository, userRepository, jwtProvider, passwordEncoder);
    }

    @AfterEach
    void tearDown() {
        SecurityTestUtils.clear();
    }

    @Test
    void findByIdReturnsAccount() {
        Account account = TestDataFactory.account(1, "john", UserRole.USER);
        when(accountRepository.findById(1)).thenReturn(Optional.of(account));

        assertSame(account, service.findById(1));
    }

    @Test
    void findByIdThrowsWhenMissing() {
        when(accountRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> service.findById(99));
    }

    @Test
    void findByLoginReturnsActiveAccount() {
        Account account = TestDataFactory.account(1, "john", UserRole.USER);
        when(accountRepository.findAccountByLoginIgnoreCase("john")).thenReturn(Optional.of(account));

        assertSame(account, service.findByLogin("john"));
    }

    @Test
    void findByLoginThrowsForUnknownLogin() {
        when(accountRepository.findAccountByLoginIgnoreCase("john")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () -> service.findByLogin("john"));
    }

    @Test
    void findByLoginThrowsForInactiveAccount() {
        Account account = TestDataFactory.account(1, "john", UserRole.USER);
        account.setActive(false);
        when(accountRepository.findAccountByLoginIgnoreCase("john")).thenReturn(Optional.of(account));

        assertThrows(UsernameNotFoundException.class, () -> service.findByLogin("john"));
    }

    @Test
    void findByLoginAndPasswordReturnsToken() {
        Account account = TestDataFactory.account(1, "john", UserRole.USER);
        when(accountRepository.findAccountByLoginIgnoreCase("john")).thenReturn(Optional.of(account));
        when(passwordEncoder.matches("secret", account.getPassword())).thenReturn(true);
        when(jwtProvider.generateToken("john")).thenReturn("jwt");

        TokenDto token = service.findByLoginAndPassword(new AccountLoginDto("john", "secret"));

        assertEquals("jwt", token.getToken());
    }

    @Test
    void findByLoginAndPasswordRejectsWrongPassword() {
        Account account = TestDataFactory.account(1, "john", UserRole.USER);
        when(accountRepository.findAccountByLoginIgnoreCase("john")).thenReturn(Optional.of(account));
        when(passwordEncoder.matches("wrong", account.getPassword())).thenReturn(false);

        assertThrows(InvalidCredentialsException.class,
                () -> service.findByLoginAndPassword(new AccountLoginDto("john", "wrong")));
    }

    @Test
    void findByLoginAndPasswordRejectsUnknownLogin() {
        when(accountRepository.findAccountByLoginIgnoreCase("john")).thenReturn(Optional.empty());

        assertThrows(InvalidCredentialsException.class,
                () -> service.findByLoginAndPassword(new AccountLoginDto("john", "secret")));
    }

    @Test
    void findByLoginAndPasswordRejectsInactiveAccount() {
        Account account = TestDataFactory.account(1, "john", UserRole.USER);
        account.setActive(false);
        when(accountRepository.findAccountByLoginIgnoreCase("john")).thenReturn(Optional.of(account));

        assertThrows(InvalidCredentialsException.class,
                () -> service.findByLoginAndPassword(new AccountLoginDto("john", "secret")));
    }

    @Test
    void saveAccountEncodesPasswordAndCreatesUser() {
        AccountRegisterDto data = new AccountRegisterDto("john@example.com", "john", "secret");
        Account saved = new Account("john@example.com", "john", "encoded", UserRole.USER);
        saved.setId(10);

        when(accountRepository.existsAccountByLoginIgnoreCase("john")).thenReturn(false);
        when(accountRepository.existsAccountByEmailIgnoreCase("john@example.com")).thenReturn(false);
        when(passwordEncoder.encode("secret")).thenReturn("encoded");
        when(accountRepository.saveAndFlush(any(Account.class))).thenReturn(saved);
        when(jwtProvider.generateToken("john")).thenReturn("jwt");

        TokenDto token = service.saveAccount(data);

        assertEquals("jwt", token.getToken());

        ArgumentCaptor<Account> accountCaptor = ArgumentCaptor.forClass(Account.class);
        verify(accountRepository).saveAndFlush(accountCaptor.capture());
        assertEquals("john@example.com", accountCaptor.getValue().getEmail());
        assertEquals("john", accountCaptor.getValue().getLogin());
        assertEquals("encoded", accountCaptor.getValue().getPassword());
        assertEquals(UserRole.USER, accountCaptor.getValue().getRole());

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        assertEquals("john", userCaptor.getValue().getFirstName());
        assertEquals("john", userCaptor.getValue().getLastName());
        assertSame(saved, userCaptor.getValue().getAccount());
    }

    @Test
    void saveAccountRejectsDuplicateLogin() {
        when(accountRepository.existsAccountByLoginIgnoreCase("john")).thenReturn(true);

        assertThrows(DuplicateAccountException.class,
                () -> service.saveAccount(new AccountRegisterDto("john@example.com", "john", "secret")));

        verify(accountRepository, never()).saveAndFlush(any(Account.class));
    }

    @Test
    void saveAccountRejectsDuplicateEmail() {
        when(accountRepository.existsAccountByLoginIgnoreCase("john")).thenReturn(false);
        when(accountRepository.existsAccountByEmailIgnoreCase("john@example.com")).thenReturn(true);

        assertThrows(DuplicateAccountException.class,
                () -> service.saveAccount(new AccountRegisterDto("john@example.com", "john", "secret")));

        verify(accountRepository, never()).saveAndFlush(any(Account.class));
    }

    @Test
    void updateAccountChangesEmailLoginAndPassword() {
        Account account = TestDataFactory.account(1, "john", UserRole.USER);
        SecurityTestUtils.authenticate(account);
        when(accountRepository.findById(1)).thenReturn(Optional.of(account));
        when(passwordEncoder.encode("new-secret")).thenReturn("encoded");

        service.updateAccount(new AccountUpdateDto(1, "new@example.com", "john2", "new-secret", UserRole.USER));

        assertEquals("new@example.com", account.getEmail());
        assertEquals("john2", account.getLogin());
        assertEquals("encoded", account.getPassword());
        verify(accountRepository).save(account);
    }

    @Test
    void updateAccountRejectsAnotherAccount() {
        SecurityTestUtils.authenticate(TestDataFactory.account(1, "john", UserRole.USER));

        assertThrows(AccessDeniedException.class, () -> service.updateAccount(
                new AccountUpdateDto(2, "new@example.com", "john2", "new-secret", UserRole.USER)));

        verify(accountRepository, never()).findById(anyInt());
    }

    @Test
    void deactivateAccountMarksItInactive() {
        Account account = TestDataFactory.account(1, "john", UserRole.USER);
        when(accountRepository.findById(1)).thenReturn(Optional.of(account));

        service.deactivateAccount(1);

        assertFalse(account.isActive());
        verify(accountRepository).save(account);
    }

    @Test
    void deactivateCurrentAccountMarksCurrentAccountInactive() {
        Account account = TestDataFactory.account(1, "john", UserRole.USER);
        SecurityTestUtils.authenticate(account);
        when(accountRepository.findById(1)).thenReturn(Optional.of(account));

        service.deactivateCurrentAccount();

        assertFalse(account.isActive());
        verify(accountRepository).save(account);
    }

    @Test
    void getCurrentAccountReturnsAuthenticatedAccount() {
        Account account = TestDataFactory.account(1, "john", UserRole.USER);
        SecurityTestUtils.authenticate(account);

        assertSame(account, service.getCurrentAccount());
    }

    @Test
    void getCurrentAccountThrowsWithoutAuthentication() {
        assertThrows(AccessDeniedException.class, () -> service.getCurrentAccount());
    }

    @Test
    void getCurrentAccountThrowsForForeignPrincipal() {
        SecurityTestUtils.authenticate(TestDataFactory.account(1, "john", UserRole.USER));
        org.springframework.security.core.context.SecurityContextHolder.getContext()
                .setAuthentication(new org.springframework.security.authentication.UsernamePasswordAuthenticationToken("john", null));

        assertThrows(AccessDeniedException.class, () -> service.getCurrentAccount());
    }

    @Test
    void isModifiableForCurrentAccountOnlyAllowsOwnAccount() {
        SecurityTestUtils.authenticate(TestDataFactory.account(1, "john", UserRole.USER));

        assertDoesNotThrow(() -> service.isModifiableForCurrentAccountOnly(1, "error"));
    }

    @Test
    void isModifiableForCurrentAccountOnlyRejectsForeignAccount() {
        SecurityTestUtils.authenticate(TestDataFactory.account(1, "john", UserRole.USER));

        AccessDeniedException exception = assertThrows(AccessDeniedException.class,
                () -> service.isModifiableForCurrentAccountOnly(2, "custom error"));

        assertEquals("custom error", exception.getMessage());
    }

    @Test
    void isModifiableForCurrentAccountOnlyUsesDefaultMessage() {
        SecurityTestUtils.authenticate(TestDataFactory.account(1, "john", UserRole.USER));

        AccessDeniedException exception = assertThrows(AccessDeniedException.class,
                () -> service.isModifiableForCurrentAccountOnly(2, ""));

        assertEquals("You cannot modify data", exception.getMessage());
    }

    @Test
    void isCurrentAccountAdminAllowsAdmin() {
        SecurityTestUtils.authenticate(TestDataFactory.account(1, "admin", UserRole.ADMIN));

        assertDoesNotThrow(() -> service.isCurrentAccountAdmin("error"));
    }

    @Test
    void isCurrentAccountAdminRejectsUser() {
        SecurityTestUtils.authenticate(TestDataFactory.account(1, "john", UserRole.USER));

        AccessDeniedException exception = assertThrows(AccessDeniedException.class,
                () -> service.isCurrentAccountAdmin("admin only"));

        assertEquals("admin only", exception.getMessage());
    }

    @Test
    void isCurrentAccountAdminUsesDefaultMessage() {
        SecurityTestUtils.authenticate(TestDataFactory.account(1, "john", UserRole.USER));

        AccessDeniedException exception = assertThrows(AccessDeniedException.class,
                () -> service.isCurrentAccountAdmin(""));

        assertEquals("You cannot modify data", exception.getMessage());
    }
}
