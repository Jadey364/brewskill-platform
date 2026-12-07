package edu.hcmute.brewskill.recommendation.controller;

import edu.hcmute.brewskill.common.response.ApiResponse;
import edu.hcmute.brewskill.recommendation.dto.RecommendationListView;
import edu.hcmute.brewskill.recommendation.service.RecommendationService;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/recommendations")
public class RecommendationController {
    private final RecommendationService recommendations;

    public RecommendationController(RecommendationService recommendations) {
        this.recommendations = recommendations;
    }

    private void noQuery(Map<String, String> query) {
        if (!query.isEmpty())
            throw new edu.hcmute.brewskill.recommendation.service.RecommendationFailure(
                    400, "VALIDATION_ERROR", "The recommendation query is invalid.");
    }

    @GetMapping("/my-recommendations")
    public ApiResponse<RecommendationListView> mine(@RequestParam Map<String, String> query) {
        noQuery(query);
        return ApiResponse.success(recommendations.myRecommendations());
    }

    @GetMapping("/baristas/{id}")
    public ApiResponse<RecommendationListView> forBarista(
            @PathVariable long id, @RequestParam Map<String, String> query) {
        noQuery(query);
        return ApiResponse.success(recommendations.forBarista(id));
    }
}
