package edu.hcmute.brewskill.assessment.controller;

import edu.hcmute.brewskill.assessment.dto.*;
import edu.hcmute.brewskill.assessment.service.AssessmentService;
import edu.hcmute.brewskill.common.response.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/assessments")
public class AssessmentController {
    private final AssessmentService assessments;

    public AssessmentController(AssessmentService assessments) {
        this.assessments = assessments;
    }

    @PostMapping("/submit")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<AssessmentView> submit(@Valid @RequestBody AssessmentInput input) {
        return ApiResponse.success(assessments.submitAssessment(input));
    }
}
