package edu.hcmute.brewskill.identity;

import static org.assertj.core.api.Assertions.*;

import edu.hcmute.brewskill.identity.dao.*;
import edu.hcmute.brewskill.identity.domain.*;
import edu.hcmute.brewskill.identity.entity.*;
import edu.hcmute.brewskill.identity.security.IdentityJwtAuthenticationConverter;
import edu.hcmute.brewskill.identity.service.*;
import edu.hcmute.brewskill.identity.service.impl.GoogleUsernameAllocator;
import edu.hcmute.brewskill.training.service.TrainingProgramService;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.*;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.*;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@SpringBootTest
@ActiveProfiles("test")
@ContextConfiguration(initializers = IdentityTestInitializer.class)
class UserIdentificationIntegrationTest {
    @Autowired UserRepository users;
    @Autowired ManagerRequestRepository requests;
    @Autowired AuthenticationCompletion completion;
    @Autowired IdentityJwtAuthenticationConverter converter;
    @Autowired JwtDecoder decoder;
    @Autowired TrainingProgramService training;
    @Autowired ManagerApprovalService approvals;
    @Autowired UserManagementService management;
    @Autowired GoogleUsernameAllocator usernames;
    @Autowired PlatformTransactionManager transactions;
    @Autowired JdbcTemplate jdbc;

    User account(String name, Role role) {
        return users.saveAndFlush(
                User.passwordUser(
                        "identity." + UUID.randomUUID(),
                        null,
                        name,
                        "synthetic-hash",
                        Set.of(role)));
    }

    void as(User user) {
        var result = completion.complete(user.getId(), user.getAuthorizationVersion());
        SecurityContextHolder.getContext()
                .setAuthentication(converter.convert(decoder.decode(result.accessToken())));
    }

    @AfterEach
    void clear() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void duplicateNamesSearchByUsernameAndKeepIdBasedTrainingAndAccountActions() {
        String name = "Same name " + UUID.randomUUID();
        var manager = account("Manager", Role.MANAGER);
        var first = account(name, Role.BARISTA);
        var second = account(name, Role.BARISTA);
        var trainer1 = account(name, Role.TRAINER);
        var trainer2 = account(name, Role.TRAINER);
        as(manager);
        assertThat(training.assignmentOptions(Role.BARISTA, name, 0, 50).items())
                .extracting(row -> row.id())
                .containsExactly(first.getId(), second.getId());
        assertThat(
                        training.assignmentOptions(
                                        Role.TRAINER,
                                        trainer2.getUsername().toUpperCase(Locale.ROOT),
                                        0,
                                        50)
                                .items())
                .singleElement()
                .satisfies(
                        row -> {
                            assertThat(row.id()).isEqualTo(trainer2.getId());
                            assertThat(row.username()).isEqualTo(trainer2.getUsername());
                        });
        assertThat(training.assignmentOptions(Role.BARISTA, second.getUsername(), 0, 50).items())
                .singleElement()
                .satisfies(row -> assertThat(row.id()).isEqualTo(second.getId()));
        var admin = account("Admin", Role.ADMIN);
        as(admin);
        assertThat(management.directory(0, 50, name, "BARISTA", "ACTIVE").items())
                .extracting(row -> row.id())
                .containsExactly(first.getId(), second.getId());
        assertThat(management.directory(0, 50, second.getUsername(), "", "").items())
                .singleElement()
                .satisfies(row -> assertThat(row.id()).isEqualTo(second.getId()));
        var locked =
                management.changeStatus(
                        second.getId(),
                        second.getAuthorizationVersion(),
                        "lock",
                        "Distinct username confirmed");
        assertThat(users.findById(first.getId()).orElseThrow().getStatus())
                .isEqualTo(AccountStatus.ACTIVE);
        assertThat(locked.id()).isEqualTo(second.getId());
        management.changeStatus(
                second.getId(), locked.version(), "unlock", "Restore selected account");
        assertThat(users.findById(second.getId()).orElseThrow().getStatus())
                .isEqualTo(AccountStatus.ACTIVE);
        assertThat(
                        management
                                .audit(
                                        0,
                                        50,
                                        second.getUsername(),
                                        "",
                                        null,
                                        second.getId(),
                                        null,
                                        null)
                                .items())
                .isNotEmpty()
                .allSatisfy(
                        row -> assertThat(row.targetUsername()).isEqualTo(second.getUsername()));
    }

    @Test
    void managerSearchAndDecisionTargetTheSelectedRequestForIdenticalNames() {
        String name = "Same candidate " + UUID.randomUUID();
        var candidates = new ArrayList<User>();
        for (int i = 0; i < 2; i++) {
            var candidate =
                    User.publicRegistration(
                            "candidate." + UUID.randomUUID(), null, name, "synthetic-hash");
            candidate.requestManager();
            candidate = users.saveAndFlush(candidate);
            requests.saveAndFlush(new ManagerRoleRequest(candidate.getId(), Instant.now()));
            candidates.add(candidate);
        }
        as(account("Approval Admin", Role.ADMIN));
        assertThat(approvals.pending(0, name)).hasSize(2);
        var selected = approvals.pending(0, candidates.get(1).getUsername()).get(0);
        assertThat(selected.userId()).isEqualTo(candidates.get(1).getId());
        approvals.review(selected.id(), true, "Verified unique applicant");
        assertThat(users.findById(candidates.get(0).getId()).orElseThrow().getRoles()).isEmpty();
        assertThat(users.findById(candidates.get(1).getId()).orElseThrow().getRoles())
                .containsExactly(Role.MANAGER);
        assertThat(approvals.history(0, "APPROVED", candidates.get(1).getUsername()))
                .singleElement()
                .satisfies(row -> assertThat(row.userId()).isEqualTo(candidates.get(1).getId()));
    }

    @Test
    void concurrentGoogleCreationAllocatesDistinctNamesAndKeepsGoogleOnlyIdentity()
            throws Exception {
        var pool = Executors.newFixedThreadPool(2);
        try {
            Callable<User> create =
                    () ->
                            new TransactionTemplate(transactions)
                                    .execute(
                                            status ->
                                                    users.saveAndFlush(
                                                            User.googleRegistration(
                                                                    "subject." + UUID.randomUUID(),
                                                                    UUID.randomUUID()
                                                                            + "@example.test",
                                                                    "Same Google name",
                                                                    usernames.allocate())));
            var first = pool.submit(create);
            var second = pool.submit(create);
            var a = first.get(15, TimeUnit.SECONDS);
            var b = second.get(15, TimeUnit.SECONDS);
            assertThat(a.getUsername()).matches("[a-z0-9._-]{3,100}").isNotEqualTo(b.getUsername());
            assertThat(a.getPasswordHash()).isNull();
            assertThat(b.getPasswordHash()).isNull();
            String subject =
                    jdbc.queryForObject(
                            "select google_subject from users where id=?", String.class, a.getId());
            assertThat(users.findIdByGoogleSubject(subject)).contains(a.getId());
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void v17BackfillsOnlyMissingGoogleNamesAndPreservesAllOtherDataAndHistory() {
        String schema = "identification_v17_test";
        try {
            Flyway.configure()
                    .dataSource(jdbc.getDataSource())
                    .schemas(schema)
                    .defaultSchema(schema)
                    .target("16")
                    .load()
                    .migrate();
            jdbc.update(
                    "INSERT INTO "
                            + schema
                            + ".users(username,email,google_subject,full_name,status,password_hash) VALUES (NULL,'old@example.test','old-subject','Same Name','ACTIVE',NULL),('kept.google','kept@example.test','kept-subject','Same Name','LOCKED',NULL),('local.user',NULL,NULL,'Same Name','ACTIVE','synthetic-hash')");
            var before =
                    jdbc.queryForList(
                            "SELECT to_jsonb(u)-'username' row FROM "
                                    + schema
                                    + ".users u ORDER BY id");
            var history =
                    jdbc.queryForList(
                            "SELECT version,checksum,success FROM "
                                    + schema
                                    + ".flyway_schema_history ORDER BY installed_rank");
            var flyway =
                    Flyway.configure()
                            .dataSource(jdbc.getDataSource())
                            .schemas(schema)
                            .defaultSchema(schema)
                            .load();
            flyway.migrate();
            flyway.validate();
            assertThat(
                            jdbc.queryForList(
                                    "SELECT to_jsonb(u)-'username' row FROM "
                                            + schema
                                            + ".users u ORDER BY id"))
                    .isEqualTo(before);
            assertThat(
                            jdbc.queryForObject(
                                    "SELECT username FROM "
                                            + schema
                                            + ".users WHERE google_subject='old-subject'",
                                    String.class))
                    .matches("[a-z0-9._-]{3,100}");
            assertThat(
                            jdbc.queryForObject(
                                    "SELECT username FROM "
                                            + schema
                                            + ".users WHERE google_subject='kept-subject'",
                                    String.class))
                    .isEqualTo("kept.google");
            assertThat(
                            jdbc.queryForObject(
                                    "SELECT username FROM "
                                            + schema
                                            + ".users WHERE google_subject IS NULL",
                                    String.class))
                    .isEqualTo("local.user");
            assertThat(
                            jdbc.queryForList(
                                    "SELECT version,checksum,success FROM "
                                            + schema
                                            + ".flyway_schema_history WHERE version IS NULL OR version::integer<=16 ORDER BY installed_rank"))
                    .isEqualTo(history);
        } finally {
            jdbc.execute("DROP SCHEMA IF EXISTS " + schema + " CASCADE");
        }
    }
}
