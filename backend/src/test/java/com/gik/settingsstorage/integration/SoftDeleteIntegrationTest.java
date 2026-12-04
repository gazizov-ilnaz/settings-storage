package com.gik.settingsstorage.integration;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class SoftDeleteIntegrationTest extends IntegrationTestSupport {

    private int createApplication(String token, String name) throws Exception {
        mockMvc.perform(post("/api/applications")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"%s"}
                                """.formatted(name)))
                .andExpect(status().isNoContent());

        MvcResult result = mockMvc.perform(get("/api/applications")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn();

        return JsonPath.read(result.getResponse().getContentAsString(), "$[0].id");
    }

    private int createSetting(String token, int applicationId) throws Exception {
        mockMvc.perform(post("/api/settings")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"applicationId":%d,"name":"theme","value":"dark"}
                                """.formatted(applicationId)))
                .andExpect(status().isNoContent());

        MvcResult result = mockMvc.perform(get("/api/settings/all/" + applicationId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn();

        return JsonPath.read(result.getResponse().getContentAsString(), "$[0].id");
    }

    @Test
    void deletingAccountDeactivatesItAndInvalidatesToken() throws Exception {
        String token = register("alice");

        mockMvc.perform(delete("/api/accounts")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        assertEquals(Boolean.FALSE, jdbcTemplate.queryForObject(
                "SELECT active FROM accounts WHERE login = ?", Boolean.class, "alice"));

        mockMvc.perform(get("/api/users/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/accounts/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"login":"alice","password":"secret"}
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deletingApplicationHidesItAndItsSettings() throws Exception {
        String token = register("bob");
        int applicationId = createApplication(token, "App");
        int settingId = createSetting(token, applicationId);

        mockMvc.perform(delete("/api/applications/" + applicationId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        assertEquals(Boolean.FALSE, jdbcTemplate.queryForObject(
                "SELECT active FROM applications WHERE id = ?", Boolean.class, applicationId));
        // Settings are kept untouched; only the application is deactivated.
        assertEquals(Boolean.TRUE, jdbcTemplate.queryForObject(
                "SELECT active FROM settings WHERE id = ?", Boolean.class, settingId));

        mockMvc.perform(get("/api/applications/" + applicationId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/settings/all/" + applicationId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/applications")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void deletingSettingHidesItButKeepsTheRow() throws Exception {
        String token = register("carol");
        int applicationId = createApplication(token, "App");
        int settingId = createSetting(token, applicationId);

        mockMvc.perform(delete("/api/settings/" + settingId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        assertEquals(Boolean.FALSE, jdbcTemplate.queryForObject(
                "SELECT active FROM settings WHERE id = ?", Boolean.class, settingId));
        assertEquals(1, jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM settings WHERE id = ?", Integer.class, settingId));

        mockMvc.perform(get("/api/settings/" + settingId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/settings/all/" + applicationId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }
}
