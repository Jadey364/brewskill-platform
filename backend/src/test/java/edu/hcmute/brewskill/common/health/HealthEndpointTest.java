package edu.hcmute.brewskill.common.health;

import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import edu.hcmute.brewskill.common.config.SecurityConfig;
import edu.hcmute.brewskill.common.health.controller.HealthController;
import edu.hcmute.brewskill.common.health.service.HealthService;
import edu.hcmute.brewskill.identity.config.AuthenticationProperties;
import edu.hcmute.brewskill.identity.security.IdentityJwtAuthenticationConverter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(HealthController.class)
@Import(SecurityConfig.class)
class HealthEndpointTest {
    @Autowired private MockMvc mvc;
    @MockitoBean private HealthService healthService;
    @MockitoBean private JwtDecoder decoder;
    @MockitoBean private IdentityJwtAuthenticationConverter identities;
    @MockitoBean private AuthenticationProperties properties;

    @Test
    void healthIsPublicAndReturnsTheSuccessEnvelope() throws Exception {
        given(healthService.isReady()).willReturn(true);
        mvc.perform(get("/api/health").contextPath("/api"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("UP"))
                .andExpect(jsonPath("$.data.service").value("brewskill-platform-backend"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void unhealthyDependencyReturnsServiceUnavailable() throws Exception {
        given(healthService.isReady()).willReturn(false);
        mvc.perform(get("/api/health").contextPath("/api"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void unfinishedEndpointsRequireAuthentication() throws Exception {
        mvc.perform(get("/api/users").contextPath("/api")).andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser
    void evenAnAuthenticatedUserCannotAccessUnfinishedEndpoints() throws Exception {
        mvc.perform(get("/api/users").contextPath("/api")).andExpect(status().isForbidden());
    }

    @Test
    void writesWithoutCsrfAreRejected() throws Exception {
        mvc.perform(post("/api/health").contextPath("/api")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser
    void onlyGetHealthIsPublic() throws Exception {
        mvc.perform(post("/api/health").contextPath("/api").with(csrf()))
                .andExpect(status().isForbidden());
    }
}
