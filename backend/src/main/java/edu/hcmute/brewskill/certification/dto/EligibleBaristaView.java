package edu.hcmute.brewskill.certification.dto;

public record EligibleBaristaView(
        Long userId,
        String fullName,
        String email,
        Double competencyScore) {
}