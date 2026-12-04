package com.gik.settingsstorage.service.application;

import com.gik.settingsstorage.controller.dto.ApplicationSaveDto;
import com.gik.settingsstorage.controller.dto.ApplicationUpdateDto;
import com.gik.settingsstorage.entity.Account;
import com.gik.settingsstorage.entity.Application;
import com.gik.settingsstorage.entity.User;
import com.gik.settingsstorage.enums.UserRole;
import com.gik.settingsstorage.repository.ApplicationRepository;
import com.gik.settingsstorage.service.account.AccountService;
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
class ApplicationServiceImpTest {

    @Mock
    private ApplicationRepository applicationRepository;

    @Mock
    private AccountService accountService;

    private ApplicationServiceImp service;

    @BeforeEach
    void setUp() {
        service = new ApplicationServiceImp(applicationRepository, accountService);
    }

    private User user() {
        Account account = TestDataFactory.account(1, "john", UserRole.USER);
        return TestDataFactory.user(account, "John", "Doe");
    }

    @Test
    void getApplicationReturnsOwnedApplication() {
        Application application = TestDataFactory.application(1, "App", user());
        when(applicationRepository.findByIdAndActiveTrue(1)).thenReturn(Optional.of(application));

        assertSame(application, service.getApplication(1));
        verify(accountService).isModifiableForCurrentAccountOnly(
                1,
                "Application does not belong to current user"
        );
    }

    @Test
    void getApplicationThrowsWhenMissing() {
        when(applicationRepository.findByIdAndActiveTrue(99)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> service.getApplication(99));
    }

    @Test
    void getApplicationsReturnsApplicationsOfCurrentAccount() {
        Account account = TestDataFactory.account(1, "john", UserRole.USER);
        TestDataFactory.user(account, "John", "Doe");
        List<Application> applications = List.of(TestDataFactory.application(1, "App", account.getUser()));

        when(accountService.getCurrentAccount()).thenReturn(account);
        when(applicationRepository.findAllByUser_IdAndActiveTrue(1)).thenReturn(applications);

        assertEquals(applications, service.getApplications());
    }

    @Test
    void saveApplicationStoresNameAndOwner() {
        Account account = TestDataFactory.account(1, "john", UserRole.USER);
        User user = TestDataFactory.user(account, "John", "Doe");
        when(accountService.getCurrentAccount()).thenReturn(account);

        service.saveApplication(new ApplicationSaveDto("New app"));

        ArgumentCaptor<Application> captor = ArgumentCaptor.forClass(Application.class);
        verify(applicationRepository).save(captor.capture());
        assertEquals("New app", captor.getValue().getName());
        assertSame(user, captor.getValue().getUser());
    }

    @Test
    void updateApplicationChangesName() {
        Application application = TestDataFactory.application(1, "App", user());
        when(applicationRepository.findByIdAndActiveTrue(1)).thenReturn(Optional.of(application));

        service.updateApplication(new ApplicationUpdateDto(1, "Renamed"));

        assertEquals("Renamed", application.getName());
        verify(applicationRepository).save(application);
    }

    @Test
    void deleteApplicationMarksItInactive() {
        Application application = TestDataFactory.application(1, "App", user());
        when(applicationRepository.findByIdAndActiveTrue(1)).thenReturn(Optional.of(application));

        service.deleteApplication(1);

        assertFalse(application.isActive());
        verify(applicationRepository).save(application);
        verify(applicationRepository, never()).delete(any(Application.class));
    }

    @Test
    void deleteApplicationRejectsForeignApplication() {
        Application application = TestDataFactory.application(1, "App", user());
        when(applicationRepository.findByIdAndActiveTrue(1)).thenReturn(Optional.of(application));
        doThrow(new AccessDeniedException("Application does not belong to current user"))
                .when(accountService)
                .isModifiableForCurrentAccountOnly(1, "Application does not belong to current user");

        assertThrows(AccessDeniedException.class, () -> service.deleteApplication(1));

        verify(applicationRepository, never()).save(any(Application.class));
    }
}
