package com.finpilot.auth.controller;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.finpilot.config.EmailService;
import java.net.URI;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class AuthControllerIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired TestRestTemplate http;
    @LocalServerPort int port;
    @MockBean EmailService email;

    @Test
    void runningApiAnswersHealthCheck() {
        var response = http.getForEntity("http://localhost:" + port + "/api/health", String.class);
        org.junit.jupiter.api.Assertions.assertEquals(200, response.getStatusCode().value());
    }

    @Test
    void openApiListsAuthenticationAndOnboardingRoutes() {
        var response = http.getForEntity("http://localhost:" + port + "/v3/api-docs", String.class);
        org.junit.jupiter.api.Assertions.assertEquals(200, response.getStatusCode().value());
        org.junit.jupiter.api.Assertions.assertTrue(response.getBody().contains("/api/auth/register"));
        org.junit.jupiter.api.Assertions.assertTrue(response.getBody().contains("/api/onboarding/complete"));
    }

    @Test
    void validationFailuresUseConsistentErrorShape() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"not-an-email\",\"password\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.details.email").exists());
    }

    @Test
    void registrationVerificationLoginRefreshAndLogoutRevokeAccess() throws Exception {
        String emailAddress = "journey-" + java.util.UUID.randomUUID() + "@example.test";
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(java.util.Map.of("firstName", "Taylor", "lastName", "Pilot", "email", emailAddress, "password", "password!42"))))
                .andExpect(status().isOk());
        ArgumentCaptor<String> message = ArgumentCaptor.forClass(String.class);
        verify(email, atLeastOnce()).send(anyString(), anyString(), message.capture());
        String verificationToken = URI.create(message.getValue()).getQuery().substring("token=".length());
        mvc.perform(get("/api/auth/verify-email").param("token", verificationToken)).andExpect(status().isOk());

        MvcResult login = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(java.util.Map.of("email", emailAddress, "password", "password!42"))))
                .andExpect(status().isOk()).andReturn();
        JsonNode loginBody = mapper.readTree(login.getResponse().getContentAsString()).path("data");
        String initialRefresh = loginBody.path("refreshToken").asText();

        MvcResult refresh = mvc.perform(post("/api/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(java.util.Map.of("refreshToken", initialRefresh))))
                .andExpect(status().isOk()).andReturn();
        JsonNode refreshed = mapper.readTree(refresh.getResponse().getContentAsString()).path("data");
        String accessToken = refreshed.path("accessToken").asText();
        String rotatedRefresh = refreshed.path("refreshToken").asText();

        mvc.perform(post("/api/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(java.util.Map.of("refreshToken", initialRefresh))))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/logout").contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(java.util.Map.of("refreshToken", rotatedRefresh))))
                .andExpect(status().isOk());
        mvc.perform(get("/api/users/me").header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void forgotAndResetPasswordInvalidatesExistingSessions() throws Exception {
        String emailAddress = "reset-" + java.util.UUID.randomUUID() + "@example.test";
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(java.util.Map.of("firstName", "Riley", "lastName", "Pilot", "email", emailAddress, "password", "password!42"))))
                .andExpect(status().isOk());
        ArgumentCaptor<String> registerMessage = ArgumentCaptor.forClass(String.class);
        verify(email, atLeastOnce()).send(anyString(), anyString(), registerMessage.capture());
        String verificationToken = URI.create(registerMessage.getAllValues().get(registerMessage.getAllValues().size() - 1)).getQuery().substring("token=".length());
        mvc.perform(get("/api/auth/verify-email").param("token", verificationToken)).andExpect(status().isOk());
        MvcResult login = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(java.util.Map.of("email", emailAddress, "password", "password!42"))))
                .andExpect(status().isOk()).andReturn();
        String oldRefresh = mapper.readTree(login.getResponse().getContentAsString()).path("data").path("refreshToken").asText();

        mvc.perform(post("/api/auth/forgot-password").contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(java.util.Map.of("email", emailAddress))))
                .andExpect(status().isOk());
        ArgumentCaptor<String> resetMessage = ArgumentCaptor.forClass(String.class);
        verify(email, atLeastOnce()).send(anyString(), anyString(), resetMessage.capture());
        String resetUrl = resetMessage.getAllValues().get(resetMessage.getAllValues().size() - 1);
        String resetToken = URI.create(resetUrl).getQuery().substring("token=".length());
        mvc.perform(post("/api/auth/reset-password").contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(java.util.Map.of("token", resetToken, "newPassword", "changed!43"))))
                .andExpect(status().isOk());
        mvc.perform(post("/api/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(java.util.Map.of("refreshToken", oldRefresh))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void onboardingPersistsAllProfileStepsAndReturnsRiskClassification() throws Exception {
        String emailAddress = "onboard-" + java.util.UUID.randomUUID() + "@example.test";
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(java.util.Map.of("firstName", "Sam", "lastName", "Pilot", "email", emailAddress, "password", "password!42"))))
                .andExpect(status().isOk());
        ArgumentCaptor<String> message = ArgumentCaptor.forClass(String.class);
        verify(email, atLeastOnce()).send(anyString(), anyString(), message.capture());
        String verificationToken = URI.create(message.getAllValues().get(message.getAllValues().size() - 1)).getQuery().substring("token=".length());
        mvc.perform(get("/api/auth/verify-email").param("token", verificationToken)).andExpect(status().isOk());

        MvcResult login = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(java.util.Map.of("email", emailAddress, "password", "password!42"))))
                .andExpect(status().isOk()).andReturn();
        String access = mapper.readTree(login.getResponse().getContentAsString()).path("data").path("accessToken").asText();
        var auth = "Bearer " + access;

        mvc.perform(post("/api/onboarding/personal-info").header("Authorization", auth).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"age\":32,\"country\":\"US\",\"dependents\":1}"))
                .andExpect(status().isOk());
        mvc.perform(post("/api/onboarding/income").header("Authorization", auth).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"monthlyIncome\":6000,\"monthlyExpenses\":3000,\"monthlyEmis\":400}"))
                .andExpect(status().isOk());
        mvc.perform(post("/api/onboarding/employment").header("Authorization", auth).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"employmentType\":\"employed\",\"industry\":\"technology\",\"yearsExperience\":8}"))
                .andExpect(status().isOk());
        mvc.perform(post("/api/onboarding/experience").header("Authorization", auth).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"experienceYears\":1,\"investmentProducts\":\"index funds\"}"))
                .andExpect(status().isOk());
        mvc.perform(post("/api/onboarding/risk-questionnaire").header("Authorization", auth).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"riskComfort\":3,\"investmentHorizon\":10,\"riskAnswer\":\"wait\"}"))
                .andExpect(status().isOk());
        mvc.perform(post("/api/onboarding/preferences").header("Authorization", auth).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"primaryGoal\":\"Build savings\",\"currency\":\"USD\",\"emailNotifications\":true}"))
                .andExpect(status().isOk());

        MvcResult complete = mvc.perform(post("/api/onboarding/complete").header("Authorization", auth))
                .andExpect(status().isOk()).andReturn();
        JsonNode profile = mapper.readTree(complete.getResponse().getContentAsString()).path("data");
        org.junit.jupiter.api.Assertions.assertEquals("Moderate", profile.path("riskCategory").asText());
        org.junit.jupiter.api.Assertions.assertEquals("Beginner", profile.path("experienceLevel").asText());
        mvc.perform(get("/api/onboarding/profile").header("Authorization", auth)).andExpect(status().isOk());
        mvc.perform(get("/api/users/me").header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.data.onboardingCompleted").value(true));
    }
}
