package com.gik.settingsstorage.service.user;

import com.gik.settingsstorage.controller.dto.UserDto;
import com.gik.settingsstorage.controller.dto.UserUpdateDto;
import com.gik.settingsstorage.entity.Account;
import com.gik.settingsstorage.entity.User;
import com.gik.settingsstorage.enums.UserRole;
import com.gik.settingsstorage.repository.UserRepository;
import com.gik.settingsstorage.service.account.AccountService;
import com.gik.settingsstorage.support.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImpTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private AccountService accountService;

    private UserServiceImp service;

    @BeforeEach
    void setUp() {
        service = new UserServiceImp(userRepository, accountService);
    }

    private User user(int id, String login, String firstName, String lastName, UserRole role) {
        Account account = TestDataFactory.account(id, login, role);
        return TestDataFactory.user(account, firstName, lastName);
    }

    @Test
    void getCurrentUserReturnsDtoOfAuthenticatedUser() {
        User user = user(1, "john", "John", "Doe", UserRole.USER);
        when(accountService.getCurrentAccount()).thenReturn(user.getAccount());

        UserDto dto = service.getCurrentUser();

        assertEquals(1, dto.getId());
        assertEquals("john", dto.getLogin());
        assertEquals("john@example.com", dto.getEmail());
        assertEquals(UserRole.USER, dto.getRole());
        assertEquals("John", dto.getFirstName());
        assertEquals("Doe", dto.getLastName());
    }

    @Test
    void getUsersReturnsActiveUsers() {
        User first = user(1, "john", "John", "Doe", UserRole.USER);
        User second = user(2, "jane", "Jane", "Roe", UserRole.ADMIN);
        when(userRepository.findAllByAccount_Active(true)).thenReturn(List.of(first, second));

        List<UserDto> users = service.getUsers();

        assertEquals(2, users.size());
        assertEquals("john", users.get(0).getLogin());
        assertEquals("jane", users.get(1).getLogin());
    }

    @Test
    void getUserDtoByIdReturnsUser() {
        User user = user(1, "john", "John", "Doe", UserRole.USER);
        when(userRepository.findById(1)).thenReturn(Optional.of(user));

        assertEquals("John", service.getUserDtoById(1).getFirstName());
    }

    @Test
    void getUserDtoByIdThrowsWhenMissing() {
        when(userRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> service.getUserDtoById(99));
    }

    @Test
    void getUserDtoByNameReturnsUser() {
        User user = user(1, "john", "John", "Doe", UserRole.USER);
        when(userRepository.findUserByFirstName("John")).thenReturn(Optional.of(user));

        assertEquals("john", service.getUserDtoByName("John").getLogin());
    }

    @Test
    void getUserDtoByNameThrowsWhenMissing() {
        when(userRepository.findUserByFirstName("Nobody")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> service.getUserDtoByName("Nobody"));
    }

    @Test
    void updateUserChangesNames() {
        User user = user(1, "john", "John", "Doe", UserRole.USER);
        when(userRepository.findById(1)).thenReturn(Optional.of(user));

        service.updateUser(new UserUpdateDto(1, "Jane", "Roe"));

        assertEquals("Jane", user.getFirstName());
        assertEquals("Roe", user.getLastName());
        verify(userRepository).save(user);
        verify(accountService).isModifiableForCurrentAccountOnly(1, "You can update only your User");
    }

    @Test
    void deleteUserDeactivatesAccount() {
        service.deleteUser(5);

        verify(accountService).isCurrentAccountAdmin("Only ADMIN have right to delete User");
        verify(accountService).deactivateAccount(5);
        verify(userRepository, never()).deleteById(5);
    }

    @Test
    void saveUserDelegatesToRepository() {
        User user = user(1, "john", "John", "Doe", UserRole.USER);

        service.saveUser(user);

        verify(userRepository).save(user);
    }

    @Test
    void getUserByIdReturnsEntity() {
        User user = user(1, "john", "John", "Doe", UserRole.USER);
        when(userRepository.findById(1)).thenReturn(Optional.of(user));

        assertSame(user, service.getUserById(1));
    }
}
