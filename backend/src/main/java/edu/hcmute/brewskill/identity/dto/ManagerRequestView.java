package edu.hcmute.brewskill.identity.dto;

import java.time.Instant;

public record ManagerRequestView(
        Long id,
        Long userId,
        String fullName,
        String username,
        String email,
        String status,
        Instant createdAt,
        Instant reviewedAt,
        Long reviewerId,
        String reason) {}
