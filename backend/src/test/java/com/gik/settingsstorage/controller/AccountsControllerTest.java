package com.gik.settingsstorage.controller;

import com.gik.settingsstorage.controller.dto.TokenDto;
import com.gik.settingsstorage.exception.DuplicateAccountException;
import com.gik.settingsstorage.exception.InvalidCredentialsException;
import com.gik.settingsstorage.security.JwtProvider;
import com.gik.settingsstorage.service.account.AccountService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AccountsController.class)
@Import(com.gik.settingsstorage.config.SecurityConfig.class)
class AccountsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AccountService accountService;

    @MockitoBean
    private JwtProvider jwtProvider;

    @Test
    void loginReturnsToken() throws Exception {
        when(accountService.findByLoginAndPassword(any())).thenReturn(new TokenDto("jwt"));

        mockMvc.perform(post("/api/accounts/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"login":"john","password":"secret"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt"));
    }

    @Test
    void loginRejectsInvalidBody() throws Exception {
        mockMvc.perform(post("/api/accounts/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"login":"","password":"x"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verify(accountService, never()).findByLoginAndPassword(any());
    }

    @Test
    void loginRejectsInvalidCredentials() throws Exception {
        when(accountService.findByLoginAndPassword(any()))
                .thenThrow(new InvalidCredentialsException("Invalid login or password"));

        mockMvc.perform(post("/api/accounts/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"login":"john","password":"secret"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void registerReturnsToken() throws Exception {
        when(accountService.saveAccount(any())).thenReturn(new TokenDto("jwt"));

        mockMvc.perform(post("/api/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"john@example.com","login":"john","password":"secret"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt"));
    }

    @Test
    void registerRejectsDuplicateAccount() throws Exception {
        when(accountService.saveAccount(any()))
                .thenThrow(new DuplicateAccountException("Login already used"));

        mockMvc.perform(post("/api/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"john@example.com","login":"john","password":"secret"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Login already used"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void updateAccountReturnsNoContent() throws Exception {
        mockMvc.perform(put("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id":1,"email":"john@example.com","login":"john","password":"secret","role":"USER"}
                                """))
                .andExpect(status().isNoContent());

        verify(accountService).updateAccount(any());
    }

    @Test
    void updateAccountRequiresAuthentication() throws Exception {
        mockMvc.perform(put("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id":1,"email":"john@example.com","login":"john","password":"secret","role":"USER"}
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "USER")
    void deleteAccountReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/accounts"))
                .andExpect(status().isNoContent());

        verify(accountService).deactivateCurrentAccount();
    }

    @Test
    void deleteAccountRequiresAuthentication() throws Exception {
        mockMvc.perform(delete("/api/accounts"))
                .andExpect(status().isUnauthorized());
    }
}
