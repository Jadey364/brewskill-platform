package edu.hcmute.brewskill.identity;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

import com.fasterxml.jackson.databind.*;
import edu.hcmute.brewskill.identity.dao.UserRepository;
import edu.hcmute.brewskill.identity.domain.*;
import edu.hcmute.brewskill.identity.dto.*;
import edu.hcmute.brewskill.identity.entity.User;
import edu.hcmute.brewskill.identity.mail.IdentityEmailSender;
import edu.hcmute.brewskill.identity.service.*;
import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.*;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.*;

@SpringBootTest(
        properties = {
            "brewskill.account-security.email-enabled=true",
            "brewskill.account-security.mail-from=tests@brewskill.test"
        })
@AutoConfigureMockMvc
@ActiveProfiles("test")
@ContextConfiguration(initializers = IdentityTestInitializer.class)
class AccountSecurityIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired UserRepository users;
    @Autowired PasswordEncoder passwords;
    @Autowired AuthenticationService authentication;
    @Autowired SessionService sessions;
    @Autowired JdbcTemplate jdbc;
    @Autowired GoogleIdentityService google;
    @Autowired AuthenticationCompletion completion;
    @MockitoBean IdentityEmailSender mail;
    private final BlockingQueue<Delivery> delivered = new LinkedBlockingQueue<>();
    private static String hash;
    private User user;
    private LoginResult login;

    @BeforeEach
    void setup() {
        jdbc.update("DELETE FROM manager_role_requests");
        users.deleteAll();
        jdbc.update("DELETE FROM identity_email_challenges");
        jdbc.update("DELETE FROM auth_request_limits");
        if (hash == null) hash = passwords.encode("Account-test-password");
        user =
                users.saveAndFlush(
                        User.passwordUser(
                                "security.user",
                                "legacy@example.test",
                                "Security User",
                                hash,
                                Set.of(Role.BARISTA)));
        login = authentication.login(new LoginRequest("security.user", "Account-test-password"));
        doAnswer(
                        call -> {
                            delivered.add(
                                    new Delivery(
                                            call.getArgument(0),
                                            call.getArgument(1),
                                            call.getArgument(2)));
                            return null;
                        })
                .when(mail)
                .send(anyString(), anyString(), anyString());
    }

    private record Delivery(String email, String code, String purpose) {
        @Override
        public String toString() {
            return "TestDelivery[redacted]";
        }
    }

    private MvcResult send(String method, String path, Object body, String bearer)
            throws Exception {
        return send(method, path, body, bearer, null);
    }

    private MvcResult send(String method, String path, Object body, String bearer, String proof)
            throws Exception {
        var builder =
                request(org.springframework.http.HttpMethod.valueOf(method), "/api" + path)
                        .contextPath("/api")
                        .servletPath(path)
                        .contentType("application/json")
                        .content(mapper.writeValueAsString(body));
        if (bearer != null) builder.header("Authorization", "Bearer " + bearer);
        else {
            var csrf =
                    mvc.perform(get("/api/auth/csrf").contextPath("/api").servletPath("/auth/csrf"))
                            .andReturn();
            var data = data(csrf);
            builder.cookie(csrf.getResponse().getCookie("XSRF-TOKEN"))
                    .header(data.path("headerName").asText(), data.path("token").asText());
        }
        if (proof != null)
            builder.cookie(new jakarta.servlet.http.Cookie("BREWSKILL_REAUTH", proof));
        return mvc.perform(builder).andReturn();
    }

    private JsonNode data(MvcResult result) throws Exception {
        return mapper.readTree(result.getResponse().getContentAsString()).path("data");
    }

    private String link(String email) throws Exception {
        var result =
                send(
                        "POST",
                        "/auth/me/email/challenges",
                        Map.of("email", email, "currentPassword", "Account-test-password"),
                        login.accessToken());
        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        return data(result).path("challengeId").asText();
    }

    private void verifyLink(String id, String code) throws Exception {
        var result =
                send(
                        "POST",
                        "/auth/me/email/verify",
                        Map.of("challengeId", id, "otp", code),
                        login.accessToken());
        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        login = new LoginResult(data(result).path("accessToken").asText(), "Bearer", 300, null);
    }

    private void verified() throws Exception {
        String id = link("verified@example.test");
        verifyLink(id, delivered.take().code());
        // Simulate passing the documented resend cooldown without wall-clock sleeps.
        jdbc.update("UPDATE identity_email_challenges SET issued_at=now()-interval '2 minutes'");
    }

    private String recover(String email) throws Exception {
        var result = send("POST", "/auth/recovery/request", Map.of("email", email), null);
        assertThat(result.getResponse().getStatus()).isEqualTo(202);
        return data(result).path("challengeId").asText();
    }

    private String resetGrant() throws Exception {
        String id = recover("verified@example.test");
        var message = delivered.poll(10, TimeUnit.SECONDS);
        assertThat(message).isNotNull();
        var result =
                send(
                        "POST",
                        "/auth/recovery/verify",
                        Map.of("challengeId", id, "otp", message.code()),
                        null);
        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        return data(result).path("authorization").asText();
    }

    @Test
    void linkingRequiresPasswordAndOnlyVerifiedEmailBecomesTrusted() throws Exception {
        assertThat(users.findById(user.getId()).orElseThrow().getEmailVerifiedAt()).isNull();
        assertThat(
                        send(
                                        "POST",
                                        "/auth/me/email/challenges",
                                        Map.of(
                                                "email",
                                                "new@example.test",
                                                "currentPassword",
                                                "wrong"),
                                        login.accessToken())
                                .getResponse()
                                .getStatus())
                .isEqualTo(400);
        String id = link(" VERIFIED@EXAMPLE.TEST ");
        Delivery message = delivered.take();
        assertThat(users.findById(user.getId()).orElseThrow().getEmail())
                .isEqualTo("legacy@example.test");
        assertThat(
                        jdbc.queryForObject(
                                "SELECT otp_mac FROM identity_email_challenges", String.class))
                .hasSize(64)
                .isNotEqualTo(message.code());
        verifyLink(id, message.code());
        User changed = users.findById(user.getId()).orElseThrow();
        assertThat(changed.getEmail()).isEqualTo("verified@example.test");
        assertThat(changed.getEmailVerifiedAt()).isNotNull();
        assertThat(
                        authentication
                                .login(
                                        new LoginRequest(
                                                "verified@example.test", "Account-test-password"))
                                .accessToken())
                .isNotBlank();
        assertThat(
                        send(
                                        "POST",
                                        "/auth/me/email/verify",
                                        Map.of("challengeId", id, "otp", message.code()),
                                        login.accessToken())
                                .getResponse()
                                .getStatus())
                .isEqualTo(400);
    }

    @Test
    void incorrectOtpAttemptsPersistAndExhaustionCannotBeBypassedWithCorrectOtp() throws Exception {
        String id = link("new@example.test");
        String code = delivered.take().code();
        String wrong = code.equals("000000") ? "000001" : "000000";
        for (int attempt = 0; attempt < 5; attempt++)
            assertThat(
                            send(
                                            "POST",
                                            "/auth/me/email/verify",
                                            Map.of("challengeId", id, "otp", wrong),
                                            login.accessToken())
                                    .getResponse()
                                    .getStatus())
                    .isEqualTo(400);
        assertThat(
                        jdbc.queryForObject(
                                "SELECT attempts FROM identity_email_challenges", Integer.class))
                .isEqualTo(5);
        assertThat(
                        send(
                                        "POST",
                                        "/auth/me/email/verify",
                                        Map.of("challengeId", id, "otp", code),
                                        login.accessToken())
                                .getResponse()
                                .getStatus())
                .isEqualTo(400);
        assertThat(users.findById(user.getId()).orElseThrow().getEmail())
                .isEqualTo("legacy@example.test");
    }

    @Test
    void expiredSupersededAndWrongPurposeCodesAreRejectedAndResendHonorsCooldown()
            throws Exception {
        String first = link("first@example.test");
        String code = delivered.take().code();
        assertThat(link("first@example.test")).isEqualTo(first);
        assertThat(delivered).isEmpty();
        jdbc.update("UPDATE identity_email_challenges SET issued_at=now()-interval '2 minutes'");
        String next = link("second@example.test");
        String nextCode = delivered.take().code();
        assertThat(next).isNotEqualTo(first);
        assertThat(
                        send(
                                        "POST",
                                        "/auth/me/email/verify",
                                        Map.of("challengeId", first, "otp", code),
                                        login.accessToken())
                                .getResponse()
                                .getStatus())
                .isEqualTo(400);
        assertThat(
                        send(
                                        "POST",
                                        "/auth/recovery/verify",
                                        Map.of("challengeId", next, "otp", nextCode),
                                        null)
                                .getResponse()
                                .getStatus())
                .isEqualTo(400);
        jdbc.update(
                "UPDATE identity_email_challenges SET issued_at=now()-interval '10 minutes',expires_at=now()-interval '1 minute'");
        assertThat(
                        send(
                                        "POST",
                                        "/auth/me/email/verify",
                                        Map.of("challengeId", next, "otp", nextCode),
                                        login.accessToken())
                                .getResponse()
                                .getStatus())
                .isEqualTo(400);
    }

    @Test
    void failedChangePreservesTrustedEmailAndRemovalPreservesUsernameAccess() throws Exception {
        verified();
        String id = link("replacement@example.test");
        Delivery message = delivered.take();
        assertThat(users.findById(user.getId()).orElseThrow().getEmail())
                .isEqualTo("verified@example.test");
        verifyLink(id, message.code());
        assertThat(users.findById(user.getId()).orElseThrow().getEmail())
                .isEqualTo("replacement@example.test");
        var removed =
                send(
                        "DELETE",
                        "/auth/me/email",
                        Map.of("currentPassword", "Account-test-password"),
                        login.accessToken());
        assertThat(removed.getResponse().getStatus()).isEqualTo(200);
        assertThat(users.findById(user.getId()).orElseThrow().getEmail()).isNull();
        assertThat(
                        authentication
                                .login(new LoginRequest("security.user", "Account-test-password"))
                                .accessToken())
                .isNotBlank();
    }

    @Test
    void recoveryResponsesAndCooldownAreUniformForUnknownLegacyInactiveAndGoogleOnlyAccounts()
            throws Exception {
        users.saveAndFlush(
                User.googleRegistration("synthetic-sub", "google@example.test", "Google User"));
        for (String email :
                List.of("unknown@example.test", "legacy@example.test", "google@example.test")) {
            String id = recover(email);
            assertThat(recover(email)).isEqualTo(id);
            assertThat(
                            send(
                                            "POST",
                                            "/auth/recovery/verify",
                                            Map.of("challengeId", id, "otp", "123456"),
                                            null)
                                    .getResponse()
                                    .getStatus())
                    .isEqualTo(400);
        }
        verify(mail, after(200).never()).send(anyString(), anyString(), eq("PASSWORD_RESET"));
    }

    @Test
    void recoveryGrantIsRestrictedSingleUseAndResetRevokesOldPasswordsAndSessions()
            throws Exception {
        verified();
        var old = authentication.login(new LoginRequest("security.user", "Account-test-password"));
        String grant = resetGrant();
        var bad =
                send(
                        "POST",
                        "/auth/recovery/reset",
                        Map.of(
                                "authorization",
                                grant,
                                "password",
                                "New-safe-password",
                                "confirmPassword",
                                "mismatch"),
                        null);
        assertThat(bad.getResponse().getStatus()).isEqualTo(400);
        var body =
                Map.of(
                        "authorization",
                        grant,
                        "password",
                        "New-safe-password",
                        "confirmPassword",
                        "New-safe-password");
        assertThat(send("POST", "/auth/recovery/reset", body, null).getResponse().getStatus())
                .isEqualTo(200);
        assertThat(send("POST", "/auth/recovery/reset", body, null).getResponse().getStatus())
                .isEqualTo(400);
        assertThatThrownBy(
                        () ->
                                authentication.login(
                                        new LoginRequest("security.user", "Account-test-password")))
                .isInstanceOf(AuthenticationFailure.class);
        assertThatThrownBy(() -> sessions.refresh(old.refresh().raw()))
                .isInstanceOf(AuthenticationFailure.class);
        assertThat(
                        authentication
                                .login(new LoginRequest("security.user", "New-safe-password"))
                                .accessToken())
                .isNotBlank();
        assertThat(jdbc.queryForList("SELECT token_hash FROM identity_reset_grants", String.class))
                .doesNotContain(grant);
    }

    @Test
    void expiredResetAndLockAfterVerificationNeverUnlockTheAccount() throws Exception {
        verified();
        String grant = resetGrant();
        jdbc.update("UPDATE identity_reset_grants SET expires_at=now()-interval '1 hour'");
        var body =
                Map.of(
                        "authorization",
                        grant,
                        "password",
                        "New-safe-password",
                        "confirmPassword",
                        "New-safe-password");
        assertThat(send("POST", "/auth/recovery/reset", body, null).getResponse().getStatus())
                .isEqualTo(400);
        jdbc.update("UPDATE identity_reset_grants SET expires_at=now()+interval '5 minutes'");
        user = users.findById(user.getId()).orElseThrow();
        user.changeStatus(AccountStatus.LOCKED);
        users.saveAndFlush(user);
        assertThat(send("POST", "/auth/recovery/reset", body, null).getResponse().getStatus())
                .isEqualTo(400);
        assertThat(users.findById(user.getId()).orElseThrow().getStatus())
                .isEqualTo(AccountStatus.LOCKED);
    }

    @Test
    void linkingRejectsDuplicateInvalidAndAnonymousRequestsAndEmailPatchCannotBypassVerification()
            throws Exception {
        users.saveAndFlush(
                User.passwordUser(
                        "other.user", "taken@example.test", "Other", hash, Set.of(Role.TRAINER)));
        assertThat(
                        send(
                                        "POST",
                                        "/auth/me/email/challenges",
                                        Map.of(
                                                "email",
                                                "taken@example.test",
                                                "currentPassword",
                                                "Account-test-password"),
                                        login.accessToken())
                                .getResponse()
                                .getStatus())
                .isEqualTo(409);
        assertThat(
                        send(
                                        "POST",
                                        "/auth/me/email/challenges",
                                        Map.of(
                                                "email",
                                                "invalid",
                                                "currentPassword",
                                                "Account-test-password"),
                                        login.accessToken())
                                .getResponse()
                                .getStatus())
                .isEqualTo(400);
        assertThat(
                        send(
                                        "POST",
                                        "/auth/me/email/challenges",
                                        Map.of(
                                                "email",
                                                "new@example.test",
                                                "currentPassword",
                                                "Account-test-password"),
                                        null)
                                .getResponse()
                                .getStatus())
                .isEqualTo(403);
        assertThat(
                        send(
                                        "PATCH",
                                        "/auth/me",
                                        Map.of("fullName", "Changed", "email", "new@example.test"),
                                        login.accessToken())
                                .getResponse()
                                .getStatus())
                .isEqualTo(409);
        assertThat(users.findById(user.getId()).orElseThrow().getFullName())
                .isEqualTo("Security User");
    }

    @Test
    void publicRecoveryRequiresCsrfEvenWithBearerAndNeverAcceptsEmailOnlyReset() throws Exception {
        for (String path :
                List.of("/auth/recovery/request", "/auth/recovery/verify", "/auth/recovery/reset"))
            assertThat(
                            mvc.perform(
                                            post("/api" + path)
                                                    .contextPath("/api")
                                                    .servletPath(path)
                                                    .header(
                                                            "Authorization",
                                                            "Bearer " + login.accessToken())
                                                    .contentType("application/json")
                                                    .content("{}"))
                                    .andReturn()
                                    .getResponse()
                                    .getStatus())
                    .isEqualTo(403);
        assertThat(
                        send(
                                        "POST",
                                        "/auth/recovery/reset",
                                        Map.of(
                                                "email",
                                                "legacy@example.test",
                                                "password",
                                                "New-safe-password",
                                                "confirmPassword",
                                                "New-safe-password"),
                                        null)
                                .getResponse()
                                .getStatus())
                .isEqualTo(400);
    }

    @Test
    void emailChangeCooldownNeverReturnsAChallengeForADifferentRecipient() throws Exception {
        String id = link("first@example.test");
        var code = delivered.take().code();
        var changed =
                send(
                        "POST",
                        "/auth/me/email/challenges",
                        Map.of(
                                "email",
                                "other@example.test",
                                "currentPassword",
                                "Account-test-password"),
                        login.accessToken());
        assertThat(changed.getResponse().getStatus()).isEqualTo(429);
        assertThat(Long.parseLong(changed.getResponse().getHeader("Retry-After"))).isPositive();
        assertThat(delivered).isEmpty();
        verifyLink(id, code);
        assertThat(users.findById(user.getId()).orElseThrow().getEmail())
                .isEqualTo("first@example.test");
    }

    @Test
    void smtpFailureIsHonestAndInvalidatesTheUndeliveredLinkChallenge() throws Exception {
        doThrow(
                        new AuthenticationFailure(
                                503, "EMAIL_DELIVERY_UNAVAILABLE", "Email could not be sent."))
                .when(mail)
                .send(anyString(), anyString(), anyString());
        var result =
                send(
                        "POST",
                        "/auth/me/email/challenges",
                        Map.of(
                                "email",
                                "new@example.test",
                                "currentPassword",
                                "Account-test-password"),
                        login.accessToken());
        assertThat(result.getResponse().getStatus()).isEqualTo(503);
        assertThat(
                        jdbc.queryForObject(
                                "SELECT consumed_at IS NOT NULL FROM identity_email_challenges",
                                Boolean.class))
                .isTrue();
        assertThat(users.findById(user.getId()).orElseThrow().getEmail())
                .isEqualTo("legacy@example.test");
    }

    @Test
    void concurrentEmailLinkingHasOneWinnerAndPreservesTheOtherAccount() throws Exception {
        String first = link("race@example.test");
        String firstCode = delivered.take().code();
        User other =
                users.saveAndFlush(
                        User.passwordUser("other.user", null, "Other", hash, Set.of(Role.TRAINER)));
        var otherLogin =
                authentication.login(new LoginRequest("other.user", "Account-test-password"));
        var second =
                send(
                        "POST",
                        "/auth/me/email/challenges",
                        Map.of(
                                "email",
                                "race@example.test",
                                "currentPassword",
                                "Account-test-password"),
                        otherLogin.accessToken());
        assertThat(second.getResponse().getStatus()).isEqualTo(200);
        String secondId = data(second).path("challengeId").asText();
        String secondCode = delivered.take().code();
        assertThat(
                        send(
                                        "POST",
                                        "/auth/me/email/verify",
                                        Map.of("challengeId", first, "otp", firstCode),
                                        otherLogin.accessToken())
                                .getResponse()
                                .getStatus())
                .isEqualTo(400);
        var gate = new CountDownLatch(1);
        var pool = Executors.newFixedThreadPool(2);
        try {
            var left =
                    pool.submit(
                            () -> {
                                gate.await();
                                return send(
                                                "POST",
                                                "/auth/me/email/verify",
                                                Map.of("challengeId", first, "otp", firstCode),
                                                login.accessToken())
                                        .getResponse()
                                        .getStatus();
                            });
            var right =
                    pool.submit(
                            () -> {
                                gate.await();
                                return send(
                                                "POST",
                                                "/auth/me/email/verify",
                                                Map.of("challengeId", secondId, "otp", secondCode),
                                                otherLogin.accessToken())
                                        .getResponse()
                                        .getStatus();
                            });
            gate.countDown();
            assertThat(List.of(left.get(20, TimeUnit.SECONDS), right.get(20, TimeUnit.SECONDS)))
                    .containsExactlyInAnyOrder(200, 409);
            assertThat(
                            jdbc.queryForObject(
                                    "SELECT count(*) FROM users WHERE email='race@example.test'",
                                    Integer.class))
                    .isEqualTo(1);
            assertThat(users.findById(user.getId())).isPresent();
            assertThat(users.findById(other.getId())).isPresent();
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void googleOnlyEmailManagementRequiresFreshSubjectBoundProofAndKeepsGoogleIdentity()
            throws Exception {
        User provider =
                User.googleRegistration("proof-subject", "provider@example.test", "Provider User");
        provider.selectRoles(Set.of(Role.BARISTA));
        provider = users.saveAndFlush(provider);
        var now = java.time.Instant.now().minusSeconds(1);
        Map<String, Object> claims =
                new HashMap<>(
                        Map.of(
                                "iss",
                                "https://accounts.google.com",
                                "sub",
                                "proof-subject",
                                "email",
                                "provider@example.test",
                                "email_verified",
                                true,
                                "auth_time",
                                now));
        var idToken =
                new org.springframework.security.oauth2.core.oidc.OidcIdToken(
                        "test-provider-token", now, now.plusSeconds(300), claims);
        var identity =
                new org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser(
                        List.of(
                                new org.springframework.security.core.authority
                                        .SimpleGrantedAuthority("OIDC_USER")),
                        idToken);
        var signedIn = completion.exchangeGoogle(google.handoff(identity));
        assertThat(
                        send(
                                        "POST",
                                        "/auth/me/email/challenges",
                                        Map.of("email", "provider.recovery@example.test"),
                                        signedIn.accessToken())
                                .getResponse()
                                .getStatus())
                .isEqualTo(403);
        String proof = google.reauthenticate(identity);
        var challenge =
                send(
                        "POST",
                        "/auth/me/email/challenges",
                        Map.of("email", "provider.recovery@example.test"),
                        signedIn.accessToken(),
                        proof);
        assertThat(challenge.getResponse().getStatus()).isEqualTo(200);
        var verified =
                send(
                        "POST",
                        "/auth/me/email/verify",
                        Map.of(
                                "challengeId",
                                data(challenge).path("challengeId").asText(),
                                "otp",
                                delivered.take().code()),
                        signedIn.accessToken());
        assertThat(verified.getResponse().getStatus()).isEqualTo(200);
        String access = data(verified).path("accessToken").asText();
        var removed =
                send("DELETE", "/auth/me/email", Map.of(), access, google.reauthenticate(identity));
        assertThat(removed.getResponse().getStatus()).isEqualTo(200);
        var retained = users.findById(provider.getId()).orElseThrow();
        assertThat(retained.hasGoogleIdentity()).isTrue();
        assertThat(retained.hasLocalPassword()).isFalse();
        assertThat(retained.getEmail()).isNull();
        assertThat(completion.exchangeGoogle(google.handoff(identity)).accessToken()).isNotBlank();
        claims.remove("auth_time");
        var withoutTime =
                new org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser(
                        identity.getAuthorities(),
                        new org.springframework.security.oauth2.core.oidc.OidcIdToken(
                                "missing-time", now, now.plusSeconds(300), claims));
        assertThatThrownBy(() -> google.reauthenticate(withoutTime))
                .isInstanceOf(AuthenticationFailure.class);
    }
}
