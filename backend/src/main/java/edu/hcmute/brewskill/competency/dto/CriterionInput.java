package edu.hcmute.brewskill.competency.dto;

public record CriterionInput(
        Long id, String name, String description, java.util.List<RubricBand> scoringGuide) {
    public CriterionInput(Long id, String name, String description) {
        this(id, name, description, null);
    }
}
