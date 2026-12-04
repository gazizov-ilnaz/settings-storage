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

class ApplicationsSettingsFlowIntegrationTest extends IntegrationTestSupport {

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

        java.util.List<Integer> ids = JsonPath.read(result.getResponse().getContentAsString(),
                "$[?(@.name == '%s')].id".formatted(name));

        return ids.get(0);
    }

    private int createSetting(String token, int applicationId, String name, String value) throws Exception {
        mockMvc.perform(post("/api/settings")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"applicationId":%d,"name":"%s","value":"%s"}
                                """.formatted(applicationId, name, value)))
                .andExpect(status().isNoContent());

        MvcResult result = mockMvc.perform(get("/api/settings/all/" + applicationId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn();

        return JsonPath.read(result.getResponse().getContentAsString(), "$[0].id");
    }

    @Test
    void applicationLifecycle() throws Exception {
        String token = register("alice");
        int applicationId = createApplication(token, "My app");

        mockMvc.perform(get("/api/applications/" + applicationId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("My app"));

        mockMvc.perform(put("/api/applications")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id":%d,"name":"Renamed app"}
                                """.formatted(applicationId)))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/applications/" + applicationId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Renamed app"));

        mockMvc.perform(delete("/api/applications/" + applicationId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/applications")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void settingsLifecycleUnderApplication() throws Exception {
        String token = register("bob");
        int applicationId = createApplication(token, "App");
        int settingId = createSetting(token, applicationId, "theme", "dark");

        mockMvc.perform(get("/api/settings/" + settingId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("theme"))
                .andExpect(jsonPath("$.value").value("dark"));

        mockMvc.perform(put("/api/settings")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id":%d,"name":"locale","value":"en"}
                                """.formatted(settingId)))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/settings/all/" + applicationId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("locale"))
                .andExpect(jsonPath("$[0].value").value("en"));

        mockMvc.perform(delete("/api/settings/" + settingId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/settings/all/" + applicationId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void settingsAreScopedToTheirApplication() throws Exception {
        String token = register("carol");
        int firstApplication = createApplication(token, "First");
        int secondApplication = createApplication(token, "Second");
        createSetting(token, firstApplication, "theme", "dark");

        mockMvc.perform(get("/api/settings/all/" + secondApplication)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void rejectsInvalidApplicationAndSettingPayloads() throws Exception {
        String token = register("dave");

        mockMvc.perform(post("/api/applications")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":""}
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/settings")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"applicationId":1,"name":"","value":""}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void missingApplicationReturnsBadRequestForUnknownId() throws Exception {
        String token = register("erin");

        mockMvc.perform(get("/api/applications/9999")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest());
    }
}
