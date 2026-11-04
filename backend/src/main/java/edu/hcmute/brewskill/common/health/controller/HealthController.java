package edu.hcmute.brewskill.common.health.controller;

import edu.hcmute.brewskill.common.health.service.HealthService;
import edu.hcmute.brewskill.common.response.ApiResponse;
import edu.hcmute.brewskill.common.response.ErrorResponse;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {
    private final HealthService healthService;

    public HealthController(HealthService healthService) {
        this.healthService = healthService;
    }

    @GetMapping("/health")
    public ResponseEntity<?> health() {
        if (!healthService.isReady()) {
            return ResponseEntity.status(503)
                    .body(
                            ErrorResponse.of(
                                    "SERVICE_UNAVAILABLE",
                                    "The service is not ready.",
                                    "/api/health"));
        }
        return ResponseEntity.ok(
                ApiResponse.success(
                        Map.of("status", "UP", "service", "brewskill-platform-backend")));
    }
}
