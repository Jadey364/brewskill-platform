package edu.hcmute.brewskill.training.controller;

import static edu.hcmute.brewskill.training.domain.TrainingValidation.queryKeys;

import edu.hcmute.brewskill.common.response.ApiResponse;
import edu.hcmute.brewskill.training.dto.*;
import edu.hcmute.brewskill.training.service.TrainingParticipationFacade;
import java.util.Map;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/training/my-programs")
public class MyTrainingProgramController {
    private final TrainingParticipationFacade participation;

    public MyTrainingProgramController(TrainingParticipationFacade participation) {
        this.participation = participation;
    }

    @GetMapping
    public ApiResponse<TrainingPage<MyProgramSummary>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(defaultValue = "") String search,
            @RequestParam Map<String, String> query) {
        queryKeys(query, "page", "size", "search");
        return ApiResponse.success(participation.getMyAssignedPrograms(search, page, size));
    }

    @GetMapping("/{id}")
    public ApiResponse<MyProgramView> get(
            @PathVariable Long id, @RequestParam Map<String, String> query) {
        queryKeys(query);
        return ApiResponse.success(participation.readMyProgram(id));
    }
}
