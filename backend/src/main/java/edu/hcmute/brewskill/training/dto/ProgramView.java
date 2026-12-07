package edu.hcmute.brewskill.training.dto;

import java.time.*;
import java.util.List;

public record ProgramView(
        Long id,
        String name,
        String description,
        LocalDate targetDate,
        String status,
        long version,
        int competencyCount,
        int assignedBaristaCount,
        Person createdBy,
        Person assignedTrainer,
        Instant createdAt,
        Instant updatedAt,
        List<LinkedSkill> skills,
        List<AssignedBarista> baristas,
        boolean canEdit,
        boolean canReassignTrainer,
        java.time.LocalDate startDate,
        java.time.LocalDate actualCompletionDate,
        DeadlineIndicator deadline) {
    public ProgramView {
        skills = List.copyOf(skills);
        baristas = List.copyOf(baristas);
    }

    public record Person(Long id, String fullName, String username) {
        public Person(Long id, String fullName) {
            this(id, fullName, null);
        }
    }

    public record LinkedSkill(
            Long linkId,
            Long skillId,
            Long groupId,
            String groupName,
            String name,
            boolean referenced) {}

    public record AssignedBarista(
            Long enrollmentId,
            Long userId,
            String fullName,
            String email,
            boolean available,
            Instant assignedAt,
            boolean referenced,
            String username) {
        public AssignedBarista(
                Long enrollmentId,
                Long userId,
                String fullName,
                String email,
                boolean available,
                Instant assignedAt,
                boolean referenced) {
            this(enrollmentId, userId, fullName, email, available, assignedAt, referenced, null);
        }
    }
}
