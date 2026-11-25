package edu.hcmute.brewskill.identity;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

import com.fasterxml.jackson.databind.*;
import org.springframework.test.web.servlet.*;

final class IdentityHttp {
    private final MockMvc mvc;
    private final ObjectMapper mapper;

    IdentityHttp(MockMvc mvc, ObjectMapper mapper) {
        this.mvc = mvc;
        this.mapper = mapper;
    }

    MvcResult post(String path, Object body, String bearer, String challenge) throws Exception {
        var csrf =
                mvc.perform(get("/api/auth/csrf").contextPath("/api").servletPath("/auth/csrf"))
                        .andReturn();
        var data = data(csrf);
        var request =
                org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post(
                                "/api" + path)
                        .contextPath("/api")
                        .servletPath(path)
                        .cookie(csrf.getResponse().getCookie("XSRF-TOKEN"))
                        .header(data.path("headerName").asText(), data.path("token").asText())
                        .contentType("application/json")
                        .content(mapper.writeValueAsString(body));
        if (bearer != null) request.header("Authorization", "Bearer " + bearer);
        if (challenge != null) request.header("X-Onboarding-Token", challenge);
        return mvc.perform(request).andReturn();
    }

    JsonNode data(MvcResult result) throws Exception {
        return mapper.readTree(result.getResponse().getContentAsString()).path("data");
    }
}
