package com.gik.settingsstorage.controller;

import com.gik.settingsstorage.controller.dto.UserDto;
import com.gik.settingsstorage.enums.UserRole;
import com.gik.settingsstorage.security.JwtProvider;
import com.gik.settingsstorage.service.account.AccountService;
import com.gik.settingsstorage.service.user.UserService;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = UsersController.class)
@Import(com.gik.settingsstorage.config.SecurityConfig.class)
class UsersControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private AccountService accountService;

    @MockitoBean
    private JwtProvider jwtProvider;

    private UserDto user() {
        return new UserDto(1, "john", "john@example.com", UserRole.USER, "John", "Doe");
    }

    @Test
    @WithMockUser(roles = "USER")
    void getCurrentUserReturnsDto() throws Exception {
        when(userService.getCurrentUser()).thenReturn(user());

        mockMvc.perform(get("/api/users/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.login").value("john"))
                .andExpect(jsonPath("$.role").value("USER"));
    }

    @Test
    void getCurrentUserRequiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/users/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getUsersReturnsListForAdmin() throws Exception {
        when(userService.getUsers()).thenReturn(List.of(user()));

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].login").value("john"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void getUserByIdReturnsDto() throws Exception {
        when(userService.getUserDtoById(1)).thenReturn(user());

        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("John"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void getUserByNameReturnsDto() throws Exception {
        when(userService.getUserDtoByName("John")).thenReturn(user());

        mockMvc.perform(get("/api/users/find").param("name", "John"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lastName").value("Doe"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void updateUserReturnsNoContent() throws Exception {
        mockMvc.perform(put("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id":1,"firstName":"Jane","lastName":"Roe"}
                                """))
                .andExpect(status().isNoContent());

        verify(userService).updateUser(any());
    }

    @Test
    @WithMockUser(roles = "USER")
    void updateUserRejectsInvalidBody() throws Exception {
        mockMvc.perform(put("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id":1,"firstName":"","lastName":""}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteUserReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/users/5"))
                .andExpect(status().isNoContent());

        verify(userService).deleteUser(5);
    }

    @Test
    void deleteUserRequiresAuthentication() throws Exception {
        mockMvc.perform(delete("/api/users/5"))
                .andExpect(status().isUnauthorized());
    }
}
