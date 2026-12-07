package edu.hcmute.brewskill.identity.dto;

import java.time.Instant;

public record AdministrativeAuditView(
        Long id,
        Long actorId,
        String actorName,
        Long targetId,
        String targetName,
        String action,
        Instant occurredAt,
        String reason,
        String beforeValue,
        String afterValue,
        String actorUsername,
        String targetUsername) {}
