package edu.hcmute.brewskill.training.controller;

import edu.hcmute.brewskill.common.response.ApiResponse;
import edu.hcmute.brewskill.training.dto.ProgramProgress;
import edu.hcmute.brewskill.training.service.TrainingProgressService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/training-programs/{programId}/progress")
public class TrainingProgressController {
    private final TrainingProgressService progress;

    public TrainingProgressController(TrainingProgressService progress) {
        this.progress = progress;
    }

    @GetMapping
    public ApiResponse<ProgramProgress> get(@PathVariable Long programId) {
        return ApiResponse.success(progress.get(programId));
    }
}
