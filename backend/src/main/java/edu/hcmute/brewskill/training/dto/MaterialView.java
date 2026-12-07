package edu.hcmute.brewskill.training.dto;

import java.time.Instant;

public record MaterialView(
        Long id,
        String title,
        String category,
        String content,
        String referenceUrl,
        Long programSkillId,
        String documentName,
        boolean documentAvailable,
        Instant updatedAt,
        Long programVersion) {
    public MaterialView withVersion(long version) {
        return new MaterialView(
                id,
                title,
                category,
                content,
                referenceUrl,
                programSkillId,
                documentName,
                documentAvailable,
                updatedAt,
                version);
    }
}
