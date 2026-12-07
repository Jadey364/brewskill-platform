package edu.hcmute.brewskill.analytics.controller;

import static edu.hcmute.brewskill.analytics.domain.AnalyticsValidation.date;
import static edu.hcmute.brewskill.analytics.domain.AnalyticsValidation.queryKeys;

import edu.hcmute.brewskill.analytics.dto.AnalyticsPage;
import edu.hcmute.brewskill.analytics.dto.BaristaProgressRow;
import edu.hcmute.brewskill.analytics.dto.CompetencyProfileView;
import edu.hcmute.brewskill.analytics.dto.StoreOverviewView;
import edu.hcmute.brewskill.analytics.service.AnalyticsService;
import edu.hcmute.brewskill.common.response.ApiResponse;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/analytics")
public class AnalyticsController {
    private final AnalyticsService analytics;

    public AnalyticsController(AnalyticsService analytics) {
        this.analytics = analytics;
    }

    @GetMapping("/my-profile")
    public ApiResponse<CompetencyProfileView> myProfile(
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to,
            @RequestParam(required = false) Long programId,
            @RequestParam Map<String, String> query) {
        queryKeys(query, "from", "to", "programId");
        return ApiResponse.success(analytics.myProfile(date(from), date(to), programId));
    }

    @GetMapping("/baristas")
    public ApiResponse<AnalyticsPage<BaristaProgressRow>> baristas(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(defaultValue = "") String search,
            @RequestParam Map<String, String> query) {
        queryKeys(query, "page", "size", "search");
        return ApiResponse.success(analytics.baristas(search, page, size));
    }

    @GetMapping("/baristas/{id}")
    public ApiResponse<CompetencyProfileView> baristaProfile(
            @PathVariable long id,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to,
            @RequestParam(required = false) Long programId,
            @RequestParam Map<String, String> query) {
        queryKeys(query, "from", "to", "programId");
        return ApiResponse.success(analytics.baristaProfile(id, date(from), date(to), programId));
    }

    @GetMapping("/overview")
    public ApiResponse<StoreOverviewView> overview(@RequestParam Map<String, String> query) {
        queryKeys(query);
        return ApiResponse.success(analytics.overview());
    }
}
