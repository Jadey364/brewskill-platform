package edu.hcmute.brewskill.identity.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "manager_role_requests")
public class ManagerRoleRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "requested_role", nullable = false, length = 16)
    private String requestedRole = "MANAGER";

    @Column(nullable = false, length = 16)
    private String status = "PENDING";

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "reviewed_at")
    private Instant reviewedAt;

    @Column(name = "reviewer_id")
    private Long reviewerId;

    @Column(length = 500)
    private String reason;

    protected ManagerRoleRequest() {}

    public ManagerRoleRequest(Long userId, Instant now) {
        this.userId = userId;
        createdAt = now;
    }

    public void review(boolean approved, Long admin, String reason, Instant now) {
        if (!"PENDING".equals(status))
            throw new IllegalStateException("This request has already been reviewed.");
        status = approved ? "APPROVED" : "REJECTED";
        reviewerId = admin;
        this.reason = reason;
        reviewedAt = now;
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public String getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getReviewedAt() {
        return reviewedAt;
    }

    public Long getReviewerId() {
        return reviewerId;
    }

    public String getReason() {
        return reason;
    }
}
