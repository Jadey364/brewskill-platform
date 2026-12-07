package edu.hcmute.brewskill.training.dto;

public record MaterialInput(
        Long version,
        String title,
        String category,
        String content,
        String referenceUrl,
        Long programSkillId) {}
