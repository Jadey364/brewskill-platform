package edu.hcmute.brewskill.recommendation.service;

import edu.hcmute.brewskill.recommendation.dto.RecommendationListView;

/** UC-06 support: gap-based training recommendations; scope enforced by the analytics facade. */
public interface RecommendationService {
    RecommendationListView myRecommendations();

    RecommendationListView forBarista(long baristaId);
}
