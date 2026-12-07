package edu.hcmute.brewskill.training.dto;

public record AssignmentOption(Long id, String fullName, String email, Long activeProgramCount) {
    public AssignmentOption(Long id, String fullName, String email) {
        this(id, fullName, email, null);
    }
}
