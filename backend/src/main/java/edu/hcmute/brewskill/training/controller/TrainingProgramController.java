package edu.hcmute.brewskill.training.controller;

import static edu.hcmute.brewskill.training.domain.TrainingValidation.invalid;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.*;
import edu.hcmute.brewskill.common.response.ApiResponse;
import edu.hcmute.brewskill.identity.domain.Role;
import edu.hcmute.brewskill.training.dto.*;
import edu.hcmute.brewskill.training.service.TrainingProgramService;
import java.time.Instant;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/training-programs")
public class TrainingProgramController {
    private final TrainingProgramService training;
    private final ObjectMapper mapper;

    public TrainingProgramController(TrainingProgramService training, ObjectMapper mapper) {
        this.training = training;
        this.mapper = mapper;
    }

    @GetMapping
    public ApiResponse<TrainingPage<ProgramSummary>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(defaultValue = "") String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long trainerId,
            @RequestParam(required = false) Long skillId,
            @RequestParam(required = false) String deadline,
            @RequestParam(defaultValue = "ID") String sort,
            @RequestParam(defaultValue = "ASC") String direction,
            @RequestParam java.util.Map<String, String> query) {
        edu.hcmute.brewskill.training.domain.TrainingValidation.queryKeys(
                query,
                "page",
                "size",
                "search",
                "status",
                "trainerId",
                "skillId",
                "deadline",
                "sort",
                "direction");
        return ApiResponse.success(
                training.list(
                        search,
                        page,
                        size,
                        new ProgramFilter(status, trainerId, skillId, deadline, sort, direction)));
    }

    @GetMapping("/{id}")
    public ApiResponse<ProgramView> get(@PathVariable Long id) {
        return ApiResponse.success(training.get(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<ProgramView> create(@RequestBody JsonNode body)
            throws JsonProcessingException {
        return new ApiResponse<>(
                true,
                "Training program created successfully.",
                training.create(input(body, false)),
                Instant.now());
    }

    @PutMapping("/{id}")
    public ApiResponse<ProgramView> update(@PathVariable Long id, @RequestBody JsonNode body)
            throws JsonProcessingException {
        return new ApiResponse<>(
                true,
                "Training program updated successfully.",
                training.update(id, input(body, true)),
                Instant.now());
    }

    @PostMapping("/{id}/lifecycle")
    public ApiResponse<ProgramView> transition(@PathVariable Long id, @RequestBody JsonNode body)
            throws JsonProcessingException {
        TrainingRequestBinding.version(body);
        return ApiResponse.success(
                training.transition(id, mapper.treeToValue(body, ProgramCommands.Lifecycle.class)));
    }

    @PostMapping("/{id}/deadline")
    public ApiResponse<ProgramView> deadline(@PathVariable Long id, @RequestBody JsonNode body)
            throws JsonProcessingException {
        TrainingRequestBinding.version(body);
        return ApiResponse.success(
                training.extendDeadline(
                        id, mapper.treeToValue(body, ProgramCommands.Deadline.class)));
    }

    private ProgramInput input(JsonNode body, boolean editing) throws JsonProcessingException {
        if (!body.isObject()) throw invalid("The program request is invalid.");
        if (editing) {
            var version = body.get("version");
            if (version == null
                    || !version.isIntegralNumber()
                    || !version.canConvertToLong()
                    || version.longValue() < 0)
                throw invalid("A current version is required only for an edit.");
        } else if (body.has("version"))
            throw invalid("Version must not be supplied when creating a program.");
        for (String field : new String[] {"name", "description", "targetDate", "startDate"}) {
            var value = body.get(field);
            if (value != null && !value.isNull() && !value.isTextual())
                throw invalid("The program request is invalid.");
        }
        for (String field : new String[] {"skillIds", "baristaIds"}) {
            var values = body.get(field);
            if (values != null && !values.isNull()) {
                if (!values.isArray()) throw invalid("The program request is invalid.");
                for (var value : values) integerId(value);
            }
        }
        if (body.hasNonNull("assignedTrainerId")) integerId(body.get("assignedTrainerId"));
        if (body.hasNonNull("targetDate")
                && !body.get("targetDate").textValue().matches("[0-9]{4}-[0-9]{2}-[0-9]{2}"))
            throw invalid("Target Date must be a valid calendar date.");
        if (body.hasNonNull("draft") && !body.get("draft").isBoolean())
            throw invalid("Draft must be a boolean.");
        if (body.hasNonNull("startDate")
                && !body.get("startDate").textValue().matches("[0-9]{4}-[0-9]{2}-[0-9]{2}"))
            throw invalid("Start Date must be a valid calendar date.");
        return mapper.treeToValue(body, ProgramInput.class);
    }

    private void integerId(JsonNode value) {
        if (!value.isIntegralNumber() || !value.canConvertToLong())
            throw invalid("Record IDs must be integers.");
    }

    @GetMapping("/assignment-options/baristas")
    public ApiResponse<TrainingPage<AssignmentOption>> baristas(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(defaultValue = "") String search) {
        return ApiResponse.success(training.assignmentOptions(Role.BARISTA, search, page, size));
    }

    @GetMapping("/assignment-options/trainers")
    public ApiResponse<TrainingPage<AssignmentOption>> trainers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(defaultValue = "") String search) {
        return ApiResponse.success(training.assignmentOptions(Role.TRAINER, search, page, size));
    }
}
