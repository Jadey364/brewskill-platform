package edu.hcmute.brewskill.identity;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.*;
import edu.hcmute.brewskill.identity.avatar.LocalAvatarStorage;
import edu.hcmute.brewskill.identity.config.*;
import edu.hcmute.brewskill.identity.dao.UserRepository;
import edu.hcmute.brewskill.identity.domain.*;
import edu.hcmute.brewskill.identity.dto.*;
import edu.hcmute.brewskill.identity.entity.User;
import edu.hcmute.brewskill.identity.service.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.*;
import org.springframework.test.web.servlet.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@ContextConfiguration(initializers = IdentityTestInitializer.class)
class ProfileIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired UserRepository users;
    @Autowired JdbcTemplate jdbc;
    @Autowired PasswordEncoder passwords;
    @Autowired AuthenticationService authentication;
    @Autowired AuthenticationCompletion completion;
    @Autowired GoogleIdentityService googleIdentities;
    @Autowired OnboardingService onboarding;
    @Autowired AvatarProperties avatarProperties;
    @Autowired org.springframework.transaction.PlatformTransactionManager transactions;
    private User user;
    private String access;
    private static String hash;
    private static final String PASSWORD = "Legacy test password!";

    @BeforeEach
    void setup() throws Exception {
        jdbc.update("DELETE FROM manager_role_requests");
        jdbc.update("DELETE FROM role_policy_remediations");
        users.deleteAll();
        if (hash == null) hash = passwords.encode(PASSWORD);
        user =
                users.saveAndFlush(
                        User.passwordUser(
                                "profile.user",
                                "profile@example.test",
                                "Profile User",
                                hash,
                                Set.of(Role.BARISTA)));
        access = authentication.login(new LoginRequest("profile.user", PASSWORD)).accessToken();
        if (Files.exists(avatarProperties.directory()))
            try (var files = Files.list(avatarProperties.directory())) {
                for (Path path : files.toList()) Files.delete(path);
            }
    }

    MvcResult call(String method, String path, Object body, String token) throws Exception {
        var request =
                org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request(
                                org.springframework.http.HttpMethod.valueOf(method), "/api" + path)
                        .contextPath("/api")
                        .servletPath(path);
        if (token != null) request.header("Authorization", "Bearer " + token);
        if (body != null)
            request.contentType("application/json").content(mapper.writeValueAsString(body));
        return mvc.perform(request).andReturn();
    }

    JsonNode data(MvcResult result) throws Exception {
        return mapper.readTree(result.getResponse().getContentAsString()).path("data");
    }

    void accept(MvcResult result) throws Exception {
        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        access = data(result).path("accessToken").asText();
        assertThat(access).isNotBlank();
    }

    MvcResult upload(byte[] image, String type, String token) throws Exception {
        return mvc.perform(
                        put("/api/auth/me/avatar")
                                .contextPath("/api")
                                .servletPath("/auth/me/avatar")
                                .header("Authorization", "Bearer " + token)
                                .header("X-Filename", "../../forbidden.svg")
                                .contentType(type)
                                .content(image))
                .andReturn();
    }

    byte[] image(String format, int rgb) throws Exception {
        BufferedImage image = new BufferedImage(12, 12, BufferedImage.TYPE_INT_RGB);
        for (int x = 0; x < 12; x++) for (int y = 0; y < 12; y++) image.setRGB(x, y, rgb);
        var output = new ByteArrayOutputStream();
        ImageIO.write(image, format, output);
        return output.toByteArray();
    }

    @ParameterizedTest
    @EnumSource(Role.class)
    void everyCompletedRoleReadsItsOwnPersistedProfile(Role role) throws Exception {
        user.replaceRoles(Set.of(role));
        user = users.saveAndFlush(user);
        access = authentication.login(new LoginRequest("profile.user", PASSWORD)).accessToken();
        MvcResult result = call("GET", "/auth/me", null, access);
        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        assertThat(data(result).path("userId").asLong()).isEqualTo(user.getId());
        assertThat(data(result).path("assignedRoles").get(0).asText()).isEqualTo(role.name());
        assertThat(data(result).path("signInMethods").get(0).asText()).isEqualTo("PASSWORD");
        assertThat(data(result).path("createdAt").asText()).isNotBlank();
        assertThat(result.getResponse().getContentAsString())
                .doesNotContain(
                        hash,
                        PASSWORD,
                        "authenticatedVersion",
                        "passwordHash",
                        "googleSubject",
                        "avatarKey");
    }

    @Test
    void profileUpdatePersistsUnicodeAndOptionalEmailAndReturnsUsableReplacementIdentity()
            throws Exception {
        String old = access;
        User other =
                users.saveAndFlush(
                        User.passwordUser("other.user", null, "Other", hash, Set.of(Role.TRAINER)));
        accept(
                call(
                        "PATCH",
                        "/auth/me",
                        Map.of("fullName", "Võ Nguyễn Ngọc Bích", "email", " NEW@example.test "),
                        access));
        var current = call("GET", "/auth/me", null, access);
        assertThat(data(current).path("fullName").asText()).isEqualTo("Võ Nguyễn Ngọc Bích");
        assertThat(data(current).path("email").asText()).isEqualTo("new@example.test");
        assertThat(call("GET", "/auth/me", null, old).getResponse().getStatus()).isEqualTo(401);
        assertThat(users.findById(other.getId()).orElseThrow().getFullName()).isEqualTo("Other");
        accept(call("PATCH", "/auth/me", Map.of("fullName", "Unicode 名字", "email", ""), access));
        assertThat(users.findById(user.getId()).orElseThrow().getEmail()).isNull();
    }

    @Test
    void duplicateEmailAndReadonlyMassAssignmentAreRejectedWithoutMutation() throws Exception {
        users.saveAndFlush(
                User.passwordUser(
                        "other.user", "taken@example.test", "Other", hash, Set.of(Role.TRAINER)));
        assertThat(
                        call(
                                        "PATCH",
                                        "/auth/me",
                                        Map.of(
                                                "fullName",
                                                "Changed",
                                                "email",
                                                "taken@example.test"),
                                        access)
                                .getResponse()
                                .getStatus())
                .isEqualTo(409);
        for (String field :
                List.of(
                        "userId",
                        "username",
                        "roles",
                        "assignedRoles",
                        "status",
                        "createdAt",
                        "googleSubject",
                        "avatarKey",
                        "passwordHash")) {
            Map<String, Object> body = new HashMap<>();
            body.put("fullName", "Changed");
            body.put(field, "forbidden");
            assertThat(call("PATCH", "/auth/me", body, access).getResponse().getStatus())
                    .isEqualTo(400);
        }
        for (Map<String, String> body :
                List.of(
                        Map.of("fullName", ""),
                        Map.of("fullName", "x".repeat(201)),
                        Map.of("fullName", "Valid", "email", "invalid")))
            assertThat(call("PATCH", "/auth/me", body, access).getResponse().getStatus())
                    .isEqualTo(400);
        assertThat(users.findById(user.getId()).orElseThrow().getFullName())
                .isEqualTo("Profile User");
    }

    @Test
    void unauthenticatedAndRestrictedOnboardingContextsCannotUseSelfService() throws Exception {
        for (String path : List.of("/auth/me", "/auth/me/avatar"))
            assertThat(call("GET", path, null, null).getResponse().getStatus()).isEqualTo(401);
        User pending =
                users.saveAndFlush(User.publicRegistration("pending.user", null, "Pending", hash));
        var context = authentication.login(new LoginRequest("pending.user", PASSWORD));
        assertThat(context.accessToken()).isNull();
        assertThat(
                        call(
                                        "PATCH",
                                        "/auth/me",
                                        Map.of("fullName", "Injected"),
                                        context.onboardingToken())
                                .getResponse()
                                .getStatus())
                .isIn(401, 403);
        assertThat(
                        call(
                                        "PATCH",
                                        "/auth/me/" + pending.getId(),
                                        Map.of("fullName", "Injected"),
                                        access)
                                .getResponse()
                                .getStatus())
                .isEqualTo(403);
    }

    @Test
    void passwordChangeVerifiesCurrentCredentialAndRevokesOldTokensAndPassword() throws Exception {
        assertThat(
                        call(
                                        "POST",
                                        "/auth/me/password",
                                        Map.of(
                                                "currentPassword",
                                                "incorrect",
                                                "newPassword",
                                                "new-safe-password"),
                                        access)
                                .getResponse()
                                .getStatus())
                .isEqualTo(400);
        assertThat(
                        call(
                                        "POST",
                                        "/auth/me/password",
                                        Map.of(
                                                "currentPassword",
                                                PASSWORD,
                                                "newPassword",
                                                "invalid password"),
                                        access)
                                .getResponse()
                                .getStatus())
                .isEqualTo(400);
        assertThat(
                        call(
                                        "POST",
                                        "/auth/me/password",
                                        Map.of(
                                                "currentPassword",
                                                PASSWORD,
                                                "newPassword",
                                                "new-safe-password"),
                                        access)
                                .getResponse()
                                .getStatus())
                .isEqualTo(200);
        assertThat(call("GET", "/auth/me", null, access).getResponse().getStatus()).isEqualTo(401);
        assertThatThrownBy(() -> authentication.login(new LoginRequest("profile.user", PASSWORD)))
                .isInstanceOf(AuthenticationFailure.class);
        assertThat(
                        authentication
                                .login(new LoginRequest("profile.user", "new-safe-password"))
                                .user()
                                .assignedRoles())
                .containsExactly(Role.BARISTA);
    }

    @Test
    void googleOnlyAccountHasNoLocalPasswordAndCannotCreateOneThroughChangePassword()
            throws Exception {
        User google =
                User.googleRegistration("profile-google-sub", "google@example.test", "Google User");
        google.selectRoles(Set.of(Role.TRAINER));
        google = users.saveAndFlush(google);
        String token =
                completion.complete(google.getId(), google.getAuthorizationVersion()).accessToken();
        assertThat(data(call("GET", "/auth/me", null, token)).path("signInMethods").get(0).asText())
                .isEqualTo("GOOGLE");
        assertThat(
                        call(
                                        "POST",
                                        "/auth/me/password",
                                        Map.of(
                                                "currentPassword",
                                                "anything",
                                                "newPassword",
                                                "new-safe-password"),
                                        token)
                                .getResponse()
                                .getStatus())
                .isEqualTo(409);
        assertThat(users.findById(google.getId()).orElseThrow().getPasswordHash()).isNull();
    }

    @Test
    void validatesActualAvatarContentSizeAndMediaType() throws Exception {
        for (var type : List.of("image/svg+xml", "text/html", "application/octet-stream"))
            assertThat(upload("<svg/>".getBytes(), type, access).getResponse().getStatus())
                    .isEqualTo(415);
        assertThat(upload("not an image".getBytes(), "image/png", access).getResponse().getStatus())
                .isEqualTo(400);
        assertThat(upload(image("png", 0x336699), "image/jpeg", access).getResponse().getStatus())
                .isEqualTo(415);
        assertThat(
                        upload(
                                        new byte[LocalAvatarStorage.MAX_UPLOAD_BYTES + 1],
                                        "image/png",
                                        access)
                                .getResponse()
                                .getStatus())
                .isEqualTo(413);
        byte[] truncatedPng = image("png", 0x336699);
        assertThat(
                        upload(Arrays.copyOf(truncatedPng, 25), "image/png", access)
                                .getResponse()
                                .getStatus())
                .isEqualTo(400);
        var oversized = new BufferedImage(4097, 1, BufferedImage.TYPE_INT_RGB);
        var oversizedBytes = new ByteArrayOutputStream();
        ImageIO.write(oversized, "png", oversizedBytes);
        assertThat(
                        upload(oversizedBytes.toByteArray(), "image/png", access)
                                .getResponse()
                                .getStatus())
                .isEqualTo(400);
        assertThat(upload(image("png", 0x336699), "image/png", access).getResponse().getStatus())
                .isEqualTo(200);
    }

    @Test
    void avatarReplacementRemovalAndOwnershipUseCanonicalPrivateFiles() throws Exception {
        accept(upload(image("jpeg", 0x112233), "image/jpeg", access));
        String oldKey = users.findById(user.getId()).orElseThrow().getAvatarKey();
        assertThat(oldKey).matches("[a-f0-9-]{36}\\.png");
        var read = call("GET", "/auth/me/avatar", null, access);
        assertThat(read.getResponse().getStatus()).isEqualTo(200);
        assertThat(
                        ImageIO.read(
                                new ByteArrayInputStream(
                                        read.getResponse().getContentAsByteArray())))
                .isNotNull();
        User other =
                users.saveAndFlush(
                        User.passwordUser("other.user", null, "Other", hash, Set.of(Role.MANAGER)));
        String otherToken =
                completion.complete(other.getId(), other.getAuthorizationVersion()).accessToken();
        assertThat(call("GET", "/auth/me/avatar", null, otherToken).getResponse().getStatus())
                .isEqualTo(404);
        accept(upload(image("png", 0x778899), "image/png", access));
        assertThat(Files.exists(avatarProperties.directory().resolve(oldKey))).isFalse();
        accept(call("DELETE", "/auth/me/avatar", null, access));
        assertThat(call("GET", "/auth/me/avatar", null, access).getResponse().getStatus())
                .isEqualTo(404);
        try (var files = Files.list(avatarProperties.directory())) {
            assertThat(files.count()).isZero();
        }
    }

    @Test
    void decodesWebpAndStripsTrailingDataWhenReencoding() throws Exception {
        byte[] webp =
                Base64.getDecoder()
                        .decode(
                                "UklGRjQAAABXRUJQVlA4ICgAAACQAQCdASoIAAgAAUAmJZACdLoAA5gA/vSIh/VcnYnxw/ubHOLZDAAA");
        accept(upload(webp, "image/webp", access));
        byte[] payload = image("png", 0x112233),
                suffix = "<script>invalid active content</script>".getBytes();
        byte[] mixed = Arrays.copyOf(payload, payload.length + suffix.length);
        System.arraycopy(suffix, 0, mixed, payload.length, suffix.length);
        accept(upload(mixed, "image/png", access));
        byte[] output =
                call("GET", "/auth/me/avatar", null, access).getResponse().getContentAsByteArray();
        assertThat(new String(output, java.nio.charset.StandardCharsets.ISO_8859_1))
                .doesNotContain("<script>");
    }

    @Test
    void concurrentUpdatesCannotOverwriteAStaleAuthenticatedVersion() throws Exception {
        var pool = Executors.newFixedThreadPool(2);
        try {
            var gate = new CountDownLatch(1);
            List<Future<Integer>> calls = new ArrayList<>();
            for (String name : List.of("First", "Second"))
                calls.add(
                        pool.submit(
                                () -> {
                                    gate.await();
                                    return call(
                                                    "PATCH",
                                                    "/auth/me",
                                                    Map.of("fullName", name),
                                                    access)
                                            .getResponse()
                                            .getStatus();
                                }));
            gate.countDown();
            assertThat(
                            List.of(
                                    calls.get(0).get(30, TimeUnit.SECONDS),
                                    calls.get(1).get(30, TimeUnit.SECONDS)))
                    .containsExactlyInAnyOrder(200, 401);
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void requestedAdminBootstrapWithoutEmailIsPersistentAndPreservesProfileAndPasswordEdits()
            throws Exception {
        var config =
                new AuthenticationProperties(
                        "brewskill",
                        "brewskill-api",
                        java.time.Duration.ofMinutes(5),
                        null,
                        null,
                        false,
                        new AuthenticationProperties.Bootstrap(
                                true,
                                "admin123",
                                null,
                                "Vo Nguyen Ngoc Bich",
                                "Synthetic-bootstrap-pass"));
        var environment = new org.springframework.mock.env.MockEnvironment();
        environment.setActiveProfiles("dev");
        var bootstrap = new DevelopmentAdminBootstrap(config, environment, users, passwords);
        new org.springframework.transaction.support.TransactionTemplate(transactions)
                .executeWithoutResult(state -> bootstrap.run(null));
        var login = authentication.login(new LoginRequest("admin123", "Synthetic-bootstrap-pass"));
        assertThat(login.onboardingToken()).isNull();
        assertThat(login.user().assignedRoles()).containsExactly(Role.ADMIN);
        access = login.accessToken();
        accept(
                call(
                        "PATCH",
                        "/auth/me",
                        Map.of("fullName", "Edited Admin", "email", "edited.admin@example.test"),
                        access));
        assertThat(
                        call(
                                        "POST",
                                        "/auth/me/password",
                                        Map.of(
                                                "currentPassword",
                                                "Synthetic-bootstrap-pass",
                                                "newPassword",
                                                "Changed-bootstrap-pass"),
                                        access)
                                .getResponse()
                                .getStatus())
                .isEqualTo(200);
        new org.springframework.transaction.support.TransactionTemplate(transactions)
                .executeWithoutResult(state -> bootstrap.run(null));
        var again = authentication.login(new LoginRequest("admin123", "Changed-bootstrap-pass"));
        assertThat(again.user().fullName()).isEqualTo("Edited Admin");
        assertThat(again.user().email()).isEqualTo("edited.admin@example.test");
        assertThat(users.findByUsername("admin123")).isPresent();
    }

    @Test
    void avatarFilesAreRemovedWhenTheDatabaseTransactionRollsBack() throws Exception {
        jdbc.execute(
                "CREATE FUNCTION reject_profile_avatar_fixture() RETURNS trigger LANGUAGE plpgsql AS $$ BEGIN IF NEW.avatar_key IS NOT NULL THEN RAISE EXCEPTION 'Avatar rollback fixture' USING ERRCODE='23514'; END IF; RETURN NEW; END $$");
        jdbc.execute(
                "CREATE TRIGGER reject_profile_avatar_fixture BEFORE UPDATE ON users FOR EACH ROW EXECUTE FUNCTION reject_profile_avatar_fixture()");
        try {
            assertThat(
                            upload(image("png", 0x336699), "image/png", access)
                                    .getResponse()
                                    .getStatus())
                    .isEqualTo(500);
            assertThat(users.findById(user.getId()).orElseThrow().getAvatarKey()).isNull();
            try (var files = Files.list(avatarProperties.directory())) {
                assertThat(files.count()).isZero();
            }
            assertThat(call("GET", "/auth/me", null, access).getResponse().getStatus())
                    .isEqualTo(200);
        } finally {
            jdbc.execute("DROP TRIGGER reject_profile_avatar_fixture ON users");
            jdbc.execute("DROP FUNCTION reject_profile_avatar_fixture()");
        }
    }

    @Test
    void providerPictureAllowlistFeedsTheSharedProfileWithoutLeakingProviderIdentifiers()
            throws Exception {
        java.time.Instant now = java.time.Instant.now();
        Map<String, Object> claims =
                new HashMap<>(
                        Map.of(
                                "iss",
                                "https://accounts.google.com",
                                "sub",
                                "picture-google-sub",
                                "email",
                                "picture@example.test",
                                "email_verified",
                                true,
                                "name",
                                "Google Picture User",
                                "picture",
                                "https://lh3.googleusercontent.com/synthetic-picture"));
        var idToken =
                new org.springframework.security.oauth2.core.oidc.OidcIdToken(
                        "synthetic-provider-id-token", now, now.plusSeconds(120), claims);
        var identity =
                new org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser(
                        List.of(
                                new org.springframework.security.core.authority
                                        .SimpleGrantedAuthority("OIDC_USER")),
                        idToken,
                        "sub");
        var restricted = completion.exchangeGoogle(googleIdentities.handoff(identity));
        var selected =
                onboarding.select(
                        restricted.onboardingToken(), new RoleSelection(Set.of(Role.TRAINER)));
        var profile = call("GET", "/auth/me", null, selected.accessToken());
        assertThat(data(profile).path("avatarUrl").asText())
                .isEqualTo("https://lh3.googleusercontent.com/synthetic-picture");
        assertThat(profile.getResponse().getContentAsString())
                .doesNotContain("picture-google-sub", "synthetic-provider-id-token");
        claims.put("picture", "https://googleusercontent.com.attacker.example/image");
        idToken =
                new org.springframework.security.oauth2.core.oidc.OidcIdToken(
                        "synthetic-provider-id-token", now, now.plusSeconds(120), claims);
        identity =
                new org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser(
                        List.of(
                                new org.springframework.security.core.authority
                                        .SimpleGrantedAuthority("OIDC_USER")),
                        idToken,
                        "sub");
        var returning = completion.exchangeGoogle(googleIdentities.handoff(identity));
        assertThat(
                        data(call("GET", "/auth/me", null, returning.accessToken()))
                                .path("avatarUrl")
                                .isNull())
                .isTrue();
    }
}
