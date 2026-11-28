package edu.hcmute.brewskill.certification.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "certificates")
public class Certificate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "barista_id", nullable = false)
    private Long baristaId;

    @Column(name = "issued_by_id", nullable = false)
    private Long issuedById;

    @Column(name = "issue_date", nullable = false)
    private Instant issueDate;

    @Column(length = 2000, nullable = false)
    private String comments;

    protected Certificate() {
    }

    public Certificate(Long baristaId, Long issuedById, Instant issueDate, String comments) {
        this.baristaId = Objects.requireNonNull(baristaId);
        this.issuedById = Objects.requireNonNull(issuedById);
        this.issueDate = Objects.requireNonNull(issueDate);
        this.comments = comments == null ? "" : comments.strip();
    }

    public Long getId() {
        return id;
    }

    public Long getBaristaId() {
        return baristaId;
    }

    public Long getIssuedById() {
        return issuedById;
    }

    public Instant getIssueDate() {
        return issueDate;
    }

    public String getComments() {
        return comments;
    }
}