package edu.hcmute.brewskill.competency.dto;

public record GroupView(
        Long id,
        String name,
        String description,
        long version,
        long skillCount,
        edu.hcmute.brewskill.competency.domain.CompetencyStatus status,
        java.time.Instant createdAt,
        java.time.Instant updatedAt) {}
