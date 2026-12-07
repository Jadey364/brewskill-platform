package edu.hcmute.brewskill.training.dto;

public record AssignmentOption(
        Long id, String fullName, String email, Long activeProgramCount, String username) {
    public AssignmentOption(Long id, String fullName, String email, Long activeProgramCount) {
        this(id, fullName, email, activeProgramCount, null);
    }

    public AssignmentOption(Long id, String fullName, String email) {
        this(id, fullName, email, null);
    }
}
