package edu.hcmute.brewskill.training.dao;

import static edu.hcmute.brewskill.training.dto.LearningResources.*;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.*;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class LearningResourceStore {
    private static final String VERSION_COLUMNS =
            """
            v.*, (SELECT ARRAY(SELECT skill_id FROM learning_resource_skills s
                WHERE s.resource_id=v.resource_id AND s.version=v.version ORDER BY skill_id)) AS skill_ids
            """;

    private final JdbcClient jdbc;
    private final ObjectMapper json;

    public LearningResourceStore(JdbcClient jdbc, ObjectMapper json) {
        this.jdbc = jdbc;
        this.json = json;
    }

    public record Resource(
            long id, long creator, long trainer, int latest, Integer approved, Instant createdAt) {}

    public record Snapshot(VersionInfo info, String sourceKey, UUID media, Content content) {}

    public record Job(long resourceId, int version, UUID claim, String mode) {}

    public record QuizAttempt(
            long id,
            Instant startedAt,
            Instant submittedAt,
            Integer score,
            List<SelectedQuestion> selection,
            List<Integer> answers) {}

    public Optional<Resource> resource(long id, boolean lock) {
        return jdbc.sql(
                        """
                SELECT r.*, (SELECT max(version) FROM learning_resource_versions v
                  WHERE v.resource_id=r.id AND v.status IN ('APPROVED','PUBLISHED')) AS approved
                FROM learning_resources r WHERE r.id=:id
                """
                                + (lock ? " FOR UPDATE OF r" : ""))
                .param("id", id)
                .query(this::resource)
                .optional();
    }

    private Resource resource(ResultSet rs, int row) throws SQLException {
        return new Resource(
                rs.getLong("id"),
                rs.getLong("creator_id"),
                rs.getLong("responsible_trainer_id"),
                rs.getInt("latest_version"),
                rs.getObject("approved", Integer.class),
                instant(rs, "created_at"));
    }

    public Optional<Snapshot> version(long id, int version) {
        return jdbc.sql(
                        "SELECT "
                                + VERSION_COLUMNS
                                + """
                FROM learning_resource_versions v WHERE resource_id=:id AND version=:version
                """)
                .param("id", id)
                .param("version", version)
                .query(
                        (rs, row) ->
                                new Snapshot(
                                        info(rs),
                                        rs.getString("source_key"),
                                        rs.getObject("video_key", UUID.class),
                                        read(rs.getString("content"), Content.class)))
                .optional();
    }

    public List<VersionInfo> versions(long id, boolean editor) {
        return jdbc.sql(
                        "SELECT "
                                + VERSION_COLUMNS
                                + """
                FROM learning_resource_versions v WHERE resource_id=:id
                AND (:editor OR status IN ('APPROVED','PUBLISHED')) ORDER BY version DESC
                """)
                .param("id", id)
                .param("editor", editor)
                .query((rs, row) -> info(rs))
                .list();
    }

    private VersionInfo info(ResultSet rs) throws SQLException {
        return new VersionInfo(
                rs.getInt("version"),
                metadata(rs),
                ContentStatus.valueOf(rs.getString("status")),
                rs.getString("source_name"),
                rs.getLong("created_by"),
                instant(rs, "created_at"),
                instant(rs, "generated_at"),
                instant(rs, "reviewed_at"),
                rs.getObject("video_key") != null);
    }

    private Metadata metadata(ResultSet rs) throws SQLException {
        return new Metadata(
                rs.getString("name"),
                rs.getString("description"),
                rs.getString("category"),
                List.of((Long[]) rs.getArray("skill_ids").getArray()));
    }

    public List<LibraryItem> library(
            long actor,
            boolean manager,
            String search,
            String category,
            String status,
            Long skill,
            boolean reusable,
            int offset,
            int limit) {
        String visible =
                """
                WITH catalogue AS (
                  SELECT r.*, (SELECT max(version) FROM learning_resource_versions a WHERE a.resource_id=r.id
                    AND a.status IN ('APPROVED','PUBLISHED')) AS approved,
                    (:manager OR r.responsible_trainer_id=:actor) AS editor
                  FROM learning_resources r
                )
                SELECT c.*,
                """;
        return jdbc.sql(
                        visible
                                + VERSION_COLUMNS
                                + """
                FROM catalogue c JOIN learning_resource_versions v ON v.resource_id=c.id
                AND v.version=CASE WHEN c.editor AND NOT :reusable THEN c.latest_version ELSE c.approved END
                WHERE (lower(v.name) LIKE :search ESCAPE '!' OR lower(v.description) LIKE :search ESCAPE '!')
                  AND (CAST(:category AS text) IS NULL OR lower(v.category)=:category)
                  AND (CAST(:status AS text) IS NULL OR v.status=:status)
                  AND (CAST(:skill AS bigint) IS NULL OR EXISTS (SELECT 1 FROM learning_resource_skills f
                    WHERE f.resource_id=c.id AND f.version=v.version AND f.skill_id=:skill))
                ORDER BY lower(v.name), c.id OFFSET :offset LIMIT :limit
                """)
                .param("actor", actor)
                .param("manager", manager)
                .param("search", search)
                .param("category", category)
                .param("status", status)
                .param("skill", skill)
                .param("reusable", reusable)
                .param("offset", offset)
                .param("limit", limit)
                .query((rs, row) -> item(resource(rs, row), info(rs), rs.getBoolean("editor")))
                .list();
    }

    public static LibraryItem item(Resource r, VersionInfo v, boolean editor) {
        return new LibraryItem(
                r.id(),
                editor ? r.latest() : Objects.requireNonNull(r.approved()),
                r.approved(),
                v.version(),
                v.metadata(),
                v.status(),
                r.creator(),
                r.trainer(),
                r.createdAt(),
                editor);
    }

    public long create(long user, long trainer) {
        return jdbc.sql(
                        """
                INSERT INTO learning_resources(creator_id,responsible_trainer_id,latest_version)
                VALUES (:actor,:trainer,1) RETURNING id
                """)
                .param("actor", user)
                .param("trainer", trainer)
                .query(Long.class)
                .single();
    }

    public void append(
            long id,
            int version,
            long actor,
            Metadata metadata,
            String key,
            String name,
            Content content,
            UUID media,
            Instant generatedAt) {
        jdbc.sql(
                        """
                INSERT INTO learning_resource_versions(resource_id,version,created_by,name,description,category,
                    source_key,source_name,content,video_key,generated_at)
                VALUES (:id,:version,:actor,:name,:description,:category,:key,:filename,
                    CAST(:content AS jsonb),:media,:generated)
                """)
                .param("id", id)
                .param("version", version)
                .param("actor", actor)
                .param("name", metadata.name())
                .param("description", metadata.description())
                .param("category", metadata.category())
                .param("key", key)
                .param("filename", name)
                .param("content", write(content))
                .param("media", media)
                .param(
                        "generated",
                        generatedAt == null
                                ? null
                                : OffsetDateTime.ofInstant(generatedAt, java.time.ZoneOffset.UTC))
                .update();
        for (Long skill : metadata.skillIds()) {
            jdbc.sql(
                            """
                    INSERT INTO learning_resource_skills(resource_id,version,skill_id) VALUES (:id,:version,:skill)
                    """)
                    .param("id", id)
                    .param("version", version)
                    .param("skill", skill)
                    .update();
        }
        if (version > 1)
            jdbc.sql("UPDATE learning_resources SET latest_version=:version WHERE id=:id")
                    .param("id", id)
                    .param("version", version)
                    .update();
    }

    private static Instant instant(ResultSet rs, String column) throws SQLException {
        OffsetDateTime value = rs.getObject(column, OffsetDateTime.class);
        return value == null ? null : value.toInstant();
    }

    private String write(Object value) {
        if (value == null) return null;
        try {
            return json.writeValueAsString(value);
        } catch (JsonProcessingException failure) {
            throw new IllegalStateException("Unable to serialize learning data.", failure);
        }
    }

    private <T> T read(String value, Class<T> type) {
        if (value == null) return null;
        try {
            return json.readValue(value, type);
        } catch (JsonProcessingException failure) {
            throw new IllegalStateException("Unable to decode learning data.", failure);
        }
    }

    public List<Audit> reviews(long id, int version) {
        return jdbc.sql(
                        """
                SELECT * FROM learning_resource_reviews WHERE resource_id=:id AND version=:version ORDER BY id
                """)
                .param("id", id)
                .param("version", version)
                .query(this::audit)
                .list();
    }

    public void review(
            long id,
            int version,
            long actor,
            String role,
            String decision,
            String comments,
            ContentStatus next) {
        jdbc.sql(
                        """
                INSERT INTO learning_resource_reviews(resource_id,version,reviewer_id,role,decision,comments)
                VALUES (:id,:version,:actor,:role,:decision,:comments)
                """)
                .param("id", id)
                .param("version", version)
                .param("actor", actor)
                .param("role", role)
                .param("decision", decision)
                .param("comments", comments)
                .update();
        status(id, version, next);
    }

    public void status(long id, int version, ContentStatus next) {
        jdbc.sql(
                        """
                UPDATE learning_resource_versions SET status=:status,reviewed_at=
                    CASE WHEN :status IN ('DRAFT','TRAINER_REVIEW','PUBLISHED') THEN reviewed_at ELSE CURRENT_TIMESTAMP END
                WHERE resource_id=:id AND version=:version
                """)
                .param("status", next.name())
                .param("id", id)
                .param("version", version)
                .update();
    }

    public Generation generation(long id, int version) {
        return jdbc.sql(
                        """
                SELECT status,stage,error,updated_at FROM learning_generation_jobs
                WHERE resource_id=:id AND version=:version
                """)
                .param("id", id)
                .param("version", version)
                .query(
                        (rs, row) ->
                                new Generation(
                                        rs.getString("status"),
                                        rs.getString("stage"),
                                        rs.getString("error"),
                                        instant(rs, "updated_at")))
                .optional()
                .orElse(null);
    }

    public void enqueue(long id, int version, String mode) {
        jdbc.sql(
                        """
                INSERT INTO learning_generation_jobs(resource_id,version,status,stage,mode)
                VALUES (:id,:version,'QUEUED','WAITING',:mode)
                """)
                .param("id", id)
                .param("version", version)
                .param("mode", mode)
                .update();
    }

    public boolean retry(long id, int version, boolean aiAvailable) {
        return jdbc.sql(
                                """
                UPDATE learning_generation_jobs SET status='QUEUED',stage='WAITING',error=NULL,
                    updated_at=CURRENT_TIMESTAMP WHERE resource_id=:id AND version=:version AND status='FAILED'
                    AND (mode='RENDER' OR :ai)
                """)
                        .param("id", id)
                        .param("version", version)
                        .param("ai", aiAvailable)
                        .update()
                == 1;
    }

    public boolean cancelGeneration(long id, int version) {
        return jdbc.sql(
                                """
                UPDATE learning_generation_jobs SET status='FAILED',stage='CANCELLED',
                    claim=NULL,lease_until=NULL,error='Generation was cancelled.',updated_at=CURRENT_TIMESTAMP
                WHERE resource_id=:id AND version=:version AND status IN ('QUEUED','RUNNING')
                """)
                        .param("id", id)
                        .param("version", version)
                        .update()
                == 1;
    }

    public void expireJobs() {
        jdbc.sql(
                        """
                UPDATE learning_generation_jobs SET status='FAILED',stage='FAILED',claim=NULL,lease_until=NULL,
                    error='The generation worker stopped. Retry this version.',updated_at=CURRENT_TIMESTAMP
                WHERE status='RUNNING' AND lease_until<CURRENT_TIMESTAMP
                """)
                .update();
    }

    public Optional<Job> claim(UUID claim, boolean aiAvailable) {
        return jdbc.sql(
                        """
                WITH candidate AS (
                  SELECT resource_id,version FROM learning_generation_jobs WHERE status='QUEUED'
                  AND (mode='RENDER' OR :ai)
                  ORDER BY updated_at, resource_id, version LIMIT 1 FOR UPDATE SKIP LOCKED
                )
                UPDATE learning_generation_jobs j SET status='RUNNING',stage='READING_PDF',claim=:claim,
                    lease_until=CURRENT_TIMESTAMP + INTERVAL '3 minutes',updated_at=CURRENT_TIMESTAMP
                FROM candidate c WHERE j.resource_id=c.resource_id AND j.version=c.version
                RETURNING j.resource_id,j.version,j.mode
                """)
                .param("claim", claim)
                .param("ai", aiAvailable)
                .query(
                        (rs, row) ->
                                new Job(
                                        rs.getLong("resource_id"),
                                        rs.getInt("version"),
                                        claim,
                                        rs.getString("mode")))
                .optional();
    }

    public boolean stage(Job job, String stage) {
        return jobUpdate(
                                job,
                                """
                UPDATE learning_generation_jobs SET stage=:stage,lease_until=CURRENT_TIMESTAMP + INTERVAL '3 minutes',
                    updated_at=CURRENT_TIMESTAMP
                WHERE resource_id=:id AND version=:version AND claim=:claim AND lease_until>CURRENT_TIMESTAMP
                """)
                        .param("stage", stage)
                        .update()
                == 1;
    }

    public void fail(Job job, String message) {
        fail(job, "FAILED", message);
    }

    public void fail(Job job, String stage, String message) {
        jobUpdate(
                        job,
                        """
                UPDATE learning_generation_jobs SET status='FAILED',stage=:stage,claim=NULL,lease_until=NULL,
                    error=:error,updated_at=CURRENT_TIMESTAMP
                WHERE resource_id=:id AND version=:version AND claim=:claim
                """)
                .param("stage", stage)
                .param("error", message)
                .update();
    }

    public boolean prepareRender(Job job, Content content) {
        if (jobUpdate(
                                job,
                                """
                UPDATE learning_generation_jobs SET mode='RENDER',stage='RENDERING_VIDEO',
                    lease_until=CURRENT_TIMESTAMP + INTERVAL '3 minutes',updated_at=CURRENT_TIMESTAMP
                WHERE resource_id=:id AND version=:version AND claim=:claim AND lease_until>CURRENT_TIMESTAMP
                """)
                        .update()
                != 1) return false;
        saveDraft(job, content, null);
        return true;
    }

    public boolean complete(Job job, Content content, UUID media) {
        String stage = media == null ? "MISSING_MEDIA" : "COMPLETE";
        if (jobUpdate(
                                job,
                                """
                UPDATE learning_generation_jobs SET status='SUCCEEDED',stage=:stage,claim=NULL,lease_until=NULL,
                    updated_at=CURRENT_TIMESTAMP
                WHERE resource_id=:id AND version=:version AND claim=:claim AND lease_until>CURRENT_TIMESTAMP
                """)
                        .param("stage", stage)
                        .update()
                != 1) return false;
        saveDraft(job, content, media);
        return true;
    }

    private void saveDraft(Job job, Content content, UUID media) {
        int changed =
                jdbc.sql(
                                """
                UPDATE learning_resource_versions SET content=CAST(:content AS jsonb),video_key=:media,
                    generated_at=COALESCE(generated_at, CURRENT_TIMESTAMP)
                WHERE resource_id=:id AND version=:version AND status='DRAFT' AND video_key IS NULL
                """)
                        .param("id", job.resourceId())
                        .param("version", job.version())
                        .param("content", write(content))
                        .param("media", media)
                        .update();
        if (changed != 1)
            throw new IllegalStateException("The claimed learning resource cannot be updated.");
    }

    private JdbcClient.StatementSpec jobUpdate(Job job, String query) {
        return jdbc.sql(query)
                .param("id", job.resourceId())
                .param("version", job.version())
                .param("claim", job.claim());
    }

    private static final String USAGE_QUERY =
            """
            SELECT u.*, p.name AS program_name, v.name AS resource_name, v.description, v.category
            FROM learning_program_usages u JOIN training_programs p ON p.id=u.program_id
            JOIN learning_resource_versions v ON v.resource_id=u.resource_id AND v.version=u.resource_version
            """;

    public List<Usage> programUsages(long programId) {
        return jdbc.sql(USAGE_QUERY + " WHERE u.program_id=:program ORDER BY u.id DESC")
                .param("program", programId)
                .query(this::usage)
                .list();
    }

    public List<Usage> resourceUsages(long resourceId, Long trainer) {
        return jdbc.sql(
                        USAGE_QUERY
                                + """
                WHERE u.resource_id=:resource AND (CAST(:trainer AS bigint) IS NULL OR p.assigned_trainer_id=:trainer)
                ORDER BY u.id DESC LIMIT 100
                """)
                .param("resource", resourceId)
                .param("trainer", trainer)
                .query(this::usage)
                .list();
    }

    public Optional<Usage> usage(long programId, long id) {
        return jdbc.sql(USAGE_QUERY + " WHERE u.program_id=:program AND u.id=:id")
                .param("program", programId)
                .param("id", id)
                .query(this::usage)
                .optional();
    }

    private Usage usage(ResultSet rs, int row) throws SQLException {
        return new Usage(
                rs.getLong("id"),
                rs.getLong("program_id"),
                rs.getString("program_name"),
                rs.getLong("resource_id"),
                rs.getInt("resource_version"),
                rs.getString("resource_name"),
                rs.getString("status"),
                rs.getInt("revision"),
                rs.getLong("attached_by"),
                instant(rs, "attached_at"),
                instant(rs, "published_at"),
                List.of());
    }

    public Usage withUsageReviews(Usage u) {
        var reviews =
                jdbc.sql("SELECT * FROM learning_usage_reviews WHERE usage_id=:id ORDER BY id")
                        .param("id", u.id())
                        .query(this::audit)
                        .list();
        return new Usage(
                u.id(),
                u.programId(),
                u.programName(),
                u.resourceId(),
                u.resourceVersion(),
                u.resourceName(),
                u.status(),
                u.revision(),
                u.attachedBy(),
                u.attachedAt(),
                u.publishedAt(),
                reviews);
    }

    private Audit audit(ResultSet rs, int row) throws SQLException {
        return new Audit(
                rs.getLong("reviewer_id"),
                rs.getString("role"),
                rs.getString("decision"),
                rs.getString("comments"),
                instant(rs, "decided_at"));
    }

    public Optional<Long> attach(long program, long resource, int version, long actor) {
        return jdbc.sql(
                        """
                INSERT INTO learning_program_usages(program_id,resource_id,resource_version,attached_by)
                VALUES (:program,:resource,:version,:actor)
                ON CONFLICT (program_id,resource_id,resource_version) DO NOTHING RETURNING id
                """)
                .param("program", program)
                .param("resource", resource)
                .param("version", version)
                .param("actor", actor)
                .query(Long.class)
                .optional();
    }

    public void usageDecision(
            Usage usage, long actor, String role, String action, String comments, String next) {
        jdbc.sql(
                        """
                INSERT INTO learning_usage_reviews(usage_id,revision,reviewer_id,role,decision,comments)
                VALUES (:id,:revision,:actor,:role,:action,:comments)
                """)
                .param("id", usage.id())
                .param("revision", usage.revision())
                .param("actor", actor)
                .param("role", role)
                .param("action", action)
                .param("comments", comments)
                .update();
        jdbc.sql(
                        """
                UPDATE learning_program_usages SET revision=revision+1,status=:next,published_at=
                    CASE WHEN :next='PUBLISHED' THEN CURRENT_TIMESTAMP ELSE NULL END
                WHERE id=:id
                """)
                .param("id", usage.id())
                .param("next", next)
                .update();
    }

    public List<LearnerUsage> published(long programId) {
        return jdbc.sql(
                        USAGE_QUERY
                                + """
                WHERE u.program_id=:program AND u.status='PUBLISHED' ORDER BY u.id DESC
                """)
                .param("program", programId)
                .query(
                        (rs, row) ->
                                new LearnerUsage(
                                        rs.getLong("id"),
                                        rs.getString("resource_name"),
                                        rs.getString("description"),
                                        rs.getString("category")))
                .list();
    }

    public Progress progress(long usage, long enrollment, long activation) {
        return participation(
                        """
                SELECT lessons_read,video_position,video_completed FROM learning_progress
                WHERE usage_id=:usage AND enrollment_id=:enrollment AND activation_version=:activation
                """,
                        usage,
                        enrollment,
                        activation)
                .query(
                        (rs, row) ->
                                new Progress(
                                        list(rs.getString("lessons_read"), Integer.class),
                                        rs.getInt("video_position"),
                                        rs.getBoolean("video_completed")))
                .optional()
                .orElse(new Progress(List.of(), 0, false));
    }

    public void saveProgress(long usage, long enrollment, long activation, Progress progress) {
        participation(
                        """
                INSERT INTO learning_progress(usage_id,enrollment_id,activation_version,lessons_read,video_position,video_completed)
                VALUES (:usage,:enrollment,:activation,CAST(:lessons AS jsonb),:position,:completed)
                ON CONFLICT (usage_id,enrollment_id,activation_version) DO UPDATE SET
                  lessons_read=EXCLUDED.lessons_read, video_position=EXCLUDED.video_position,
                  video_completed=EXCLUDED.video_completed, updated_at=CURRENT_TIMESTAMP
                """,
                        usage,
                        enrollment,
                        activation)
                .param("lessons", write(progress.lessonsRead()))
                .param("position", progress.videoPosition())
                .param("completed", progress.videoCompleted())
                .update();
    }

    private JdbcClient.StatementSpec participation(
            String query, long usage, long enrollment, long activation) {
        return jdbc.sql(query)
                .param("usage", usage)
                .param("enrollment", enrollment)
                .param("activation", activation);
    }

    public List<QuizAttempt> bankAttempts(long learner, long resource, int version, int limit) {
        return jdbc.sql(
                        """
                SELECT * FROM learning_quiz_attempts WHERE learner_id=:learner AND resource_id=:resource
                AND resource_version=:version ORDER BY id DESC LIMIT :limit
                """)
                .param("learner", learner)
                .param("resource", resource)
                .param("version", version)
                .param("limit", limit)
                .query(this::attempt)
                .list();
    }

    public List<QuizAttempt> history(long usage, long learner, int offset, int limit) {
        return jdbc.sql(
                        """
                SELECT * FROM learning_quiz_attempts WHERE usage_id=:usage AND learner_id=:learner
                AND submitted_at IS NOT NULL ORDER BY submitted_at DESC,id DESC OFFSET :offset LIMIT :limit
                """)
                .param("usage", usage)
                .param("learner", learner)
                .param("offset", offset)
                .param("limit", limit)
                .query(this::attempt)
                .list();
    }

    public Integer bestScore(long usage, long learner) {
        return jdbc.sql(
                        "SELECT max(score) FROM learning_quiz_attempts WHERE usage_id=:usage AND learner_id=:learner")
                .param("usage", usage)
                .param("learner", learner)
                .query(Integer.class)
                .optional()
                .orElse(null);
    }

    public Optional<QuizAttempt> ownAttempt(long id, long usage, long learner, Long activation) {
        return jdbc.sql(
                        """
                SELECT * FROM learning_quiz_attempts WHERE id=:id AND usage_id=:usage AND learner_id=:learner
                AND (CAST(:activation AS bigint) IS NULL OR activation_version=:activation)
                """)
                .param("id", id)
                .param("usage", usage)
                .param("learner", learner)
                .param("activation", activation)
                .query(this::attempt)
                .optional();
    }

    private QuizAttempt attempt(ResultSet rs, int row) throws SQLException {
        return new QuizAttempt(
                rs.getLong("id"),
                instant(rs, "started_at"),
                instant(rs, "submitted_at"),
                rs.getObject("score", Integer.class),
                list(rs.getString("selection"), SelectedQuestion.class),
                list(rs.getString("answers"), Integer.class));
    }

    public QuizAttempt start(
            Usage usage,
            long enrollment,
            long activation,
            long learner,
            List<SelectedQuestion> selected) {
        return participation(
                        """
                INSERT INTO learning_quiz_attempts(usage_id,enrollment_id,activation_version,learner_id,resource_id,resource_version,selection)
                VALUES (:usage,:enrollment,:activation,:learner,:resource,:version,CAST(:selection AS jsonb)) RETURNING *
                """,
                        usage.id(),
                        enrollment,
                        activation)
                .param("learner", learner)
                .param("resource", usage.resourceId())
                .param("version", usage.resourceVersion())
                .param("selection", write(selected))
                .query(this::attempt)
                .single();
    }

    public QuizAttempt grade(long attempt, List<Integer> answers, int score) {
        return jdbc.sql(
                        """
                UPDATE learning_quiz_attempts SET answers=CAST(:answers AS jsonb),score=:score,submitted_at=CURRENT_TIMESTAMP
                WHERE id=:id AND submitted_at IS NULL RETURNING *
                """)
                .param("id", attempt)
                .param("answers", write(answers))
                .param("score", score)
                .query(this::attempt)
                .single();
    }

    public record QuestionHistory(int question, boolean correct) {}

    public Set<Integer> seenQuestions(long learner, long resource, int version) {
        return new HashSet<>(
                jdbc.sql(
                                """
                SELECT DISTINCT (s.value->>'question')::integer
                FROM learning_quiz_attempts a CROSS JOIN LATERAL jsonb_array_elements(a.selection) s(value)
                WHERE a.learner_id=:learner AND a.resource_id=:resource AND a.resource_version=:version
                """)
                        .param("learner", learner)
                        .param("resource", resource)
                        .param("version", version)
                        .query(Integer.class)
                        .list());
    }

    public List<QuestionHistory> questionHistory(
            long usage, long learner, List<Question> questions) {
        return jdbc.sql(
                        """
                SELECT DISTINCT ON (question) (s.value->>'question')::integer AS question,
                  (s.value->'optionOrder'->((a.answers->>(s.ordinality-1)::integer)::integer))::integer AS choice
                FROM learning_quiz_attempts a
                CROSS JOIN LATERAL jsonb_array_elements(a.selection) WITH ORDINALITY AS s(value,ordinality)
                WHERE a.usage_id=:usage AND a.learner_id=:learner AND a.submitted_at IS NOT NULL
                ORDER BY question,a.submitted_at DESC,a.id DESC
                """)
                .param("usage", usage)
                .param("learner", learner)
                .query(
                        (rs, row) -> {
                            int index = rs.getInt("question");
                            return new QuestionHistory(
                                    index,
                                    rs.getInt("choice") == questions.get(index).correctOption());
                        })
                .list();
    }

    private <T> List<T> list(String value, Class<T> type) {
        if (value == null) return List.of();
        try {
            return json.readValue(
                    value, json.getTypeFactory().constructCollectionType(List.class, type));
        } catch (JsonProcessingException failure) {
            throw new IllegalStateException("Unable to decode learning data.", failure);
        }
    }
}
