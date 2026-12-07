package edu.hcmute.brewskill.training.entity;

import static edu.hcmute.brewskill.training.domain.TrainingValidation.*;

import edu.hcmute.brewskill.training.dto.*;
import jakarta.persistence.*;
import java.net.URI;
import java.time.Instant;
import java.util.Set;

@Entity
@Table(name = "training_materials")
public class TrainingMaterial {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "program_id", nullable = false, updatable = false)
    private Long programId;

    @Column(name = "program_skill_id")
    private Long programSkillId;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, length = 24)
    private String category;

    @Column(nullable = false, length = 20000)
    private String content;

    @Column(name = "reference_url", length = 2048)
    private String referenceUrl;

    @Column(name = "document_key", length = 64)
    private String documentKey;

    @Column(name = "document_name", length = 200)
    private String documentName;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected TrainingMaterial() {}

    public TrainingMaterial(Long programId, MaterialInput input, Instant now) {
        positive(programId);
        this.programId = programId;
        createdAt = now;
        update(input, now);
    }

    public void update(MaterialInput input, Instant now) {
        if (input == null
                || input.title() == null
                || input.title().strip().isEmpty()
                || input.title().strip().length() > 200)
            throw invalid("Material Title is required and must not exceed 200 characters.");
        if (input.category() == null
                || !Set.of("THEORY_NOTE", "REFERENCE_LINK", "PDF_DOCUMENT")
                        .contains(input.category()))
            throw invalid("Select a valid material category.");
        if (category != null && !category.equals(input.category()))
            throw invalid("Material category cannot be changed. Add a new material instead.");
        String text = input.content() == null ? "" : input.content().strip();
        if (text.length() > 20000 || input.category().equals("THEORY_NOTE") && text.isEmpty())
            throw invalid("Theory content is required and must not exceed 20000 characters.");
        String link = input.referenceUrl();
        if (input.category().equals("REFERENCE_LINK")) {
            try {
                if (link == null
                        || link.length() > 2048
                        || link.chars()
                                .anyMatch(
                                        c ->
                                                Character.isWhitespace(c)
                                                        || Character.isISOControl(c)))
                    throw new IllegalArgumentException();
                var uri = new URI(link);
                if (!"https".equalsIgnoreCase(uri.getScheme())
                        || uri.getHost() == null
                        || uri.getUserInfo() != null
                        || uri.getPort() != -1 && uri.getPort() != 443)
                    throw new IllegalArgumentException();
            } catch (Exception failure) {
                throw invalid(
                        "Reference links must be valid HTTPS URLs without embedded credentials.");
            }
        } else if (link != null && !link.isEmpty())
            throw invalid("Only reference-link materials accept a URL.");
        title = input.title().strip();
        category = input.category();
        content = text;
        referenceUrl = category.equals("REFERENCE_LINK") ? link : null;
        if (input.programSkillId() != null) positive(input.programSkillId());
        programSkillId = input.programSkillId();
        updatedAt = now;
    }

    public void attach(String key, String name, Instant now) {
        if (!category.equals("PDF_DOCUMENT"))
            throw invalid("Only PDF Document materials accept a document.");
        documentKey = key;
        documentName = name;
        updatedAt = now;
    }

    public MaterialView view() {
        return new MaterialView(
                id,
                title,
                category,
                content,
                referenceUrl,
                programSkillId,
                documentName,
                documentKey != null,
                updatedAt,
                null);
    }

    public Long getId() {
        return id;
    }

    public Long getProgramId() {
        return programId;
    }

    public Long getProgramSkillId() {
        return programSkillId;
    }

    public String getDocumentKey() {
        return documentKey;
    }

    public String getDocumentName() {
        return documentName;
    }

    public MaterialInput copyInput(Long linkId) {
        return new MaterialInput(null, title, category, content, referenceUrl, linkId);
    }
}
