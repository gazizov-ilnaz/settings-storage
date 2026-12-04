package com.gik.settingsstorage.integration;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AccessControlIntegrationTest extends IntegrationTestSupport {

    private int currentUserId(String token) throws Exception {
        MvcResult result = mockMvc.perform(get("/api/users/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn();

        return JsonPath.read(result.getResponse().getContentAsString(), "$.id");
    }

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

    @Test
    void userCannotAccessAnotherUsersApplication() throws Exception {
        String alice = register("alice");
        int applicationId = createApplication(alice, "Alice app");

        String bob = register("bob");

        mockMvc.perform(get("/api/applications/" + applicationId)
                        .header("Authorization", "Bearer " + bob))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/applications/" + applicationId)
                        .header("Authorization", "Bearer " + bob))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/applications")
                        .header("Authorization", "Bearer " + bob))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void userCannotAccessAnotherUsersSetting() throws Exception {
        String alice = register("alice");
        int applicationId = createApplication(alice, "Alice app");
        mockMvc.perform(post("/api/settings")
                        .header("Authorization", "Bearer " + alice)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"applicationId":%d,"name":"theme","value":"dark"}
                                """.formatted(applicationId)))
                .andExpect(status().isNoContent());

        MvcResult settings = mockMvc.perform(get("/api/settings/all/" + applicationId)
                        .header("Authorization", "Bearer " + alice))
                .andExpect(status().isOk())
                .andReturn();
        int settingId = JsonPath.read(settings.getResponse().getContentAsString(), "$[0].id");

        String bob = register("bob");

        mockMvc.perform(get("/api/settings/" + settingId)
                        .header("Authorization", "Bearer " + bob))
                .andExpect(status().isForbidden());
    }

    @Test
    void userCannotUpdateAnotherUsersProfile() throws Exception {
        String alice = register("alice");
        int aliceId = currentUserId(alice);
        String bob = register("bob");

        mockMvc.perform(put("/api/users")
                        .header("Authorization", "Bearer " + bob)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id":%d,"firstName":"Hacked","lastName":"Name"}
                                """.formatted(aliceId)))
                .andExpect(status().isForbidden());
    }

    @Test
    void userCannotDeleteUsers() throws Exception {
        String alice = register("alice");
        int aliceId = currentUserId(alice);
        String bob = register("bob");

        mockMvc.perform(delete("/api/users/" + aliceId)
                        .header("Authorization", "Bearer " + bob))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanListAndDeactivateUsers() throws Exception {
        String alice = register("alice");
        int aliceId = currentUserId(alice);

        String admin = register("adminUser");
        jdbcTemplate.update("UPDATE accounts SET role = 1 WHERE login = ?", "adminUser");

        mockMvc.perform(get("/api/users")
                        .header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        mockMvc.perform(delete("/api/users/" + aliceId)
                        .header("Authorization", "Bearer " + admin))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/users")
                        .header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].login").value("adminUser"));
    }

    @Test
    void userCanUpdateOwnAccountAndLoginWithNewCredentials() throws Exception {
        String token = register("alice");
        int id = currentUserId(token);

        mockMvc.perform(put("/api/accounts")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id":%d,"email":"new@example.com","login":"alice2","password":"new-secret","role":"USER"}
                                """.formatted(id)))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/accounts/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"login":"alice2","password":"new-secret"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    void userCannotUpdateAnotherUsersAccount() throws Exception {
        String alice = register("alice");
        int aliceId = currentUserId(alice);
        String bob = register("bob");

        mockMvc.perform(put("/api/accounts")
                        .header("Authorization", "Bearer " + bob)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id":%d,"email":"hacked@example.com","login":"hacked","password":"secret","role":"USER"}
                                """.formatted(aliceId)))
                .andExpect(status().isForbidden());
    }
}
