package edu.hcmute.brewskill.training.controller;

import static edu.hcmute.brewskill.training.domain.TrainingValidation.queryKeys;

import edu.hcmute.brewskill.common.response.ApiResponse;
import edu.hcmute.brewskill.training.dto.*;
import edu.hcmute.brewskill.training.service.AssignmentNoticeService;
import java.util.Map;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/training/assignment-notices")
public class AssignmentNoticeController {
    private final AssignmentNoticeService notices;

    public AssignmentNoticeController(AssignmentNoticeService notices) {
        this.notices = notices;
    }

    @GetMapping
    public ApiResponse<TrainingPage<AssignmentNoticeView>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam Map<String, String> query) {
        queryKeys(query, "page", "size");
        return ApiResponse.success(notices.listMine(page, size));
    }
}
