package com.gik.settingsstorage.controller;

import com.gik.settingsstorage.entity.Account;
import com.gik.settingsstorage.entity.Application;
import com.gik.settingsstorage.entity.User;
import com.gik.settingsstorage.enums.UserRole;
import com.gik.settingsstorage.security.JwtProvider;
import com.gik.settingsstorage.service.account.AccountService;
import com.gik.settingsstorage.service.application.ApplicationService;
import com.gik.settingsstorage.support.TestDataFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = ApplicationsController.class)
@Import(com.gik.settingsstorage.config.SecurityConfig.class)
class ApplicationsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ApplicationService applicationService;

    @MockitoBean
    private AccountService accountService;

    @MockitoBean
    private JwtProvider jwtProvider;

    private Application application() {
        Account account = TestDataFactory.account(1, "john", UserRole.USER);
        User user = TestDataFactory.user(account, "John", "Doe");
        return TestDataFactory.application(1, "App", user);
    }

    @Test
    @WithMockUser(roles = "USER")
    void getApplicationsReturnsList() throws Exception {
        when(applicationService.getApplications()).thenReturn(List.of(application()));

        mockMvc.perform(get("/api/applications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("App"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void getApplicationReturnsOne() throws Exception {
        when(applicationService.getApplication(1)).thenReturn(application());

        mockMvc.perform(get("/api/applications/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("App"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void saveApplicationReturnsNoContent() throws Exception {
        mockMvc.perform(post("/api/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"New app"}
                                """))
                .andExpect(status().isNoContent());

        verify(applicationService).saveApplication(any());
    }

    @Test
    @WithMockUser(roles = "USER")
    void saveApplicationRejectsInvalidName() throws Exception {
        mockMvc.perform(post("/api/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":""}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "USER")
    void updateApplicationReturnsNoContent() throws Exception {
        mockMvc.perform(put("/api/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id":1,"name":"Renamed"}
                                """))
                .andExpect(status().isNoContent());

        verify(applicationService).updateApplication(any());
    }

    @Test
    @WithMockUser(roles = "USER")
    void deleteApplicationReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/applications/1"))
                .andExpect(status().isNoContent());

        verify(applicationService).deleteApplication(1);
    }

    @Test
    void getApplicationsRequiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/applications"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "USER")
    void accessDeniedIsForbidden() throws Exception {
        when(applicationService.getApplication(1))
                .thenThrow(new AccessDeniedException("Application does not belong to current user"));

        mockMvc.perform(get("/api/applications/1"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "USER")
    void invalidPathVariableIsBadRequest() throws Exception {
        mockMvc.perform(get("/api/applications/abc"))
                .andExpect(status().isBadRequest());
    }
}
