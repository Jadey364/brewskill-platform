package edu.hcmute.brewskill.training.dto;

public record CompetencyUsage(long programs, long activePrograms, long learningResources) {
    public CompetencyUsage(long programs, long activePrograms) {
        this(programs, activePrograms, 0);
    }
}
