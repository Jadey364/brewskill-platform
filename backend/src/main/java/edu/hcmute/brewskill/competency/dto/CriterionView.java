package edu.hcmute.brewskill.competency.dto;

public record CriterionView(
        Long id,
        String name,
        String description,
        java.util.List<RubricBand> scoringGuide,
        Integer position) {
    public CriterionView(Long id, String name, String description) {
        this(id, name, description, java.util.List.of(), null);
    }
}
