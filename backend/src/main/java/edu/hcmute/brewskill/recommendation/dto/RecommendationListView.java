package edu.hcmute.brewskill.recommendation.dto;

import java.util.List;

public record RecommendationListView(
        Long baristaId,
        String baristaName,
        boolean hasData,
        double targetScore,
        List<TrainingRecommendation> items) {
    public RecommendationListView {
        items = List.copyOf(items);
    }
}
