package edu.hcmute.brewskill.training.dao;

import static edu.hcmute.brewskill.training.dto.LearningResources.*;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class PracticalMediaStore {
    private final JdbcClient jdbc;

    public PracticalMediaStore(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public List<PracticalMedia> list(long actor, boolean manager, Long skill, String pattern) {
        return jdbc.sql(
                        """
                SELECT * FROM learning_practical_media
                WHERE (:manager OR owner_id=:actor OR status='APPROVED')
                AND (CAST(:skill AS bigint) IS NULL OR skill_id=:skill)
                AND lower(technique || ' ' || description || ' ' || tags) LIKE :pattern
                ORDER BY created_at DESC, id LIMIT 100
                """)
                .param("manager", manager)
                .param("actor", actor)
                .param("skill", skill)
                .param("pattern", pattern)
                .query(this::map)
                .list();
    }

    public List<PracticalMedia> candidates(List<Long> skillIds) {
        return jdbc.sql(
                        """
                SELECT * FROM learning_practical_media WHERE status='APPROVED' AND skill_id IN (:skills)
                ORDER BY created_at DESC, id LIMIT 30
                """)
                .param("skills", skillIds)
                .query(this::map)
                .list();
    }

    public Optional<PracticalMedia> find(UUID id) {
        return jdbc.sql("SELECT * FROM learning_practical_media WHERE id=:id")
                .param("id", id)
                .query(this::map)
                .optional();
    }

    public PracticalMedia insert(PracticalMedia media) {
        var details = media.details();
        return jdbc.sql(
                        """
                INSERT INTO learning_practical_media(id,owner_id,skill_id,kind,technique,description,
                    classification,tags,author,license,attribution,source_url,mime_type,size_bytes,duration_ms)
                VALUES (:id,:owner,:skill,:kind,:technique,:description,:classification,:tags,:author,
                    :license,:attribution,:url,:mime,:bytes,:duration) RETURNING *
                """)
                .param("id", media.id())
                .param("owner", media.ownerId())
                .param("skill", details.skillId())
                .param("kind", media.kind())
                .param("technique", details.technique())
                .param("description", details.description())
                .param("classification", details.classification())
                .param("tags", details.tags())
                .param("author", details.author())
                .param("license", details.license())
                .param("attribution", details.attribution())
                .param("url", details.sourceUrl())
                .param("mime", media.mimeType())
                .param("bytes", media.sizeBytes())
                .param("duration", media.durationMs())
                .query(this::map)
                .single();
    }

    public Optional<PracticalMedia> review(UUID id, long reviewer, String decision, String note) {
        return jdbc.sql(
                        """
                UPDATE learning_practical_media SET status=:decision,reviewer_id=:reviewer,
                    review_note=:note,reviewed_at=CURRENT_TIMESTAMP
                WHERE id=:id AND status='DRAFT' AND owner_id<>:reviewer RETURNING *
                """)
                .param("id", id)
                .param("reviewer", reviewer)
                .param("decision", decision)
                .param("note", note)
                .query(this::map)
                .optional();
    }

    private PracticalMedia map(ResultSet row, int index) throws SQLException {
        var details =
                new PracticalMediaInput(
                        row.getLong("skill_id"),
                        row.getString("technique"),
                        row.getString("description"),
                        row.getString("classification"),
                        row.getString("tags"),
                        row.getString("author"),
                        row.getString("license"),
                        row.getString("attribution"),
                        row.getString("source_url"));
        var reviewed = row.getTimestamp("reviewed_at");
        return new PracticalMedia(
                row.getObject("id", UUID.class),
                row.getLong("owner_id"),
                details,
                row.getString("kind"),
                row.getString("mime_type"),
                row.getLong("size_bytes"),
                row.getInt("duration_ms"),
                row.getString("status"),
                row.getObject("reviewer_id", Long.class),
                row.getString("review_note"),
                reviewed == null ? null : reviewed.toInstant());
    }
}
