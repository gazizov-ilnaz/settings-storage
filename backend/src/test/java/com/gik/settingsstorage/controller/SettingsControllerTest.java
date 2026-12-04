package com.gik.settingsstorage.controller;

import com.gik.settingsstorage.entity.Account;
import com.gik.settingsstorage.entity.Application;
import com.gik.settingsstorage.entity.Setting;
import com.gik.settingsstorage.entity.User;
import com.gik.settingsstorage.enums.UserRole;
import com.gik.settingsstorage.security.JwtProvider;
import com.gik.settingsstorage.service.account.AccountService;
import com.gik.settingsstorage.service.setting.SettingService;
import com.gik.settingsstorage.support.TestDataFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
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

@WebMvcTest(controllers = SettingsController.class)
@Import(com.gik.settingsstorage.config.SecurityConfig.class)
class SettingsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SettingService settingService;

    @MockitoBean
    private AccountService accountService;

    @MockitoBean
    private JwtProvider jwtProvider;

    private Setting setting() {
        Account account = TestDataFactory.account(1, "john", UserRole.USER);
        User user = TestDataFactory.user(account, "John", "Doe");
        Application application = TestDataFactory.application(1, "App", user);
        return TestDataFactory.setting(1, "theme", "dark", application);
    }

    @Test
    @WithMockUser(roles = "USER")
    void getAllSettingsReturnsList() throws Exception {
        when(settingService.getAllSettings(1)).thenReturn(List.of(setting()));

        mockMvc.perform(get("/api/settings/all/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("theme"))
                .andExpect(jsonPath("$[0].value").value("dark"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void getSettingReturnsOne() throws Exception {
        when(settingService.getSetting(1)).thenReturn(setting());

        mockMvc.perform(get("/api/settings/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("theme"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void saveSettingReturnsNoContent() throws Exception {
        mockMvc.perform(post("/api/settings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"applicationId":1,"name":"theme","value":"dark"}
                                """))
                .andExpect(status().isNoContent());

        verify(settingService).saveSetting(any());
    }

    @Test
    @WithMockUser(roles = "USER")
    void saveSettingRejectsInvalidBody() throws Exception {
        mockMvc.perform(post("/api/settings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"applicationId":1,"name":"","value":""}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "USER")
    void updateSettingReturnsNoContent() throws Exception {
        mockMvc.perform(put("/api/settings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id":1,"name":"theme","value":"light"}
                                """))
                .andExpect(status().isNoContent());

        verify(settingService).updateSetting(any());
    }

    @Test
    @WithMockUser(roles = "USER")
    void deleteSettingReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/settings/1"))
                .andExpect(status().isNoContent());

        verify(settingService).deleteSetting(1);
    }

    @Test
    void getSettingsRequiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/settings/all/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "USER")
    void invalidPathVariableIsBadRequest() throws Exception {
        mockMvc.perform(get("/api/settings/abc"))
                .andExpect(status().isBadRequest());
    }
}
