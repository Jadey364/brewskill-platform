package edu.hcmute.brewskill.practice.controller;

import edu.hcmute.brewskill.common.response.ApiResponse;
import edu.hcmute.brewskill.practice.dto.*;
import edu.hcmute.brewskill.practice.service.PracticeFailure;
import edu.hcmute.brewskill.practice.service.PracticeService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/practice")
public class PracticeController {

    private final PracticeService practice;

    public PracticeController(PracticeService practice) {
        this.practice = practice;
    }

    @PostMapping("/submit")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<PracticeEvidenceView> submit(
            @Valid @RequestBody PracticeEvidenceInput input) {
        return ApiResponse.success(practice.submitEvidence(input));
    }

    @GetMapping("/pending")
    public ApiResponse<List<PendingEvidenceView>> listPending() {
        return ApiResponse.success(practice.listPendingEvidence());
    }

    @GetMapping("/pending/{id}")
    public ApiResponse<PendingEvidenceView> getPending(@PathVariable Long id) {
        PendingEvidenceView view = practice.getPendingEvidenceWithCriteria(id);

        if (view == null) {
            throw new PracticeFailure(404, "NOT_FOUND", "Evidence not found or already assessed.");
        }

        return ApiResponse.success(view);
    }
}
