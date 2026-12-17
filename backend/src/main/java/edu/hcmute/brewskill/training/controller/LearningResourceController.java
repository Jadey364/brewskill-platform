package edu.hcmute.brewskill.training.controller;

import static edu.hcmute.brewskill.training.dto.LearningResources.*;

import edu.hcmute.brewskill.common.response.ApiResponse;
import edu.hcmute.brewskill.training.service.LearningResourceService;
import edu.hcmute.brewskill.training.service.LearningResourceService.*;
import edu.hcmute.brewskill.training.service.PracticalMediaService;
import edu.hcmute.brewskill.training.service.TrainingFailure;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/learning")
public class LearningResourceController {
    private final LearningResourceService service;
    private final PracticalMediaService practical;

    public LearningResourceController(
            LearningResourceService service, PracticalMediaService practical) {
        this.service = service;
        this.practical = practical;
    }

    @GetMapping("/practical-media")
    public ApiResponse<List<PracticalMedia>> practicalMedia(
            @RequestParam(required = false) Long skill,
            @RequestParam(required = false) String search) {
        return ApiResponse.success(practical.list(skill, search));
    }

    @PostMapping(value = "/practical-media", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<PracticalMedia> uploadPractical(
            @RequestPart PracticalMediaInput details, @RequestPart MultipartFile file)
            throws IOException {
        try (var input = file.getInputStream()) {
            return ApiResponse.success(
                    practical.upload(details, file.getContentType(), file.getSize(), input));
        }
    }

    @GetMapping("/practical-media/{id}/file")
    public ResponseEntity<Resource> practicalFile(@PathVariable UUID id) {
        return serve(practical.read(id));
    }

    @PostMapping("/practical-media/{id}/review")
    public ApiResponse<PracticalMedia> reviewPractical(
            @PathVariable UUID id, @RequestBody Command decision) {
        return ApiResponse.success(practical.review(id, decision));
    }

    @GetMapping("/library")
    public ApiResponse<List<LibraryItem>> library(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long skill,
            @RequestParam(defaultValue = "false") boolean reusable,
            @RequestParam(defaultValue = "0") int page) {
        return ApiResponse.success(
                service.library(search, category, status, skill, reusable, page));
    }

    @PostMapping(value = "/library", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<ResourceView> create(
            @RequestPart Edit details, @RequestPart MultipartFile source) throws IOException {
        return ApiResponse.success(service.create(details, upload(source)));
    }

    @GetMapping("/library/{id}")
    public ApiResponse<ResourceView> details(
            @PathVariable long id, @RequestParam(required = false) Integer version) {
        return ApiResponse.success(service.resource(id, version));
    }

    @PutMapping(value = "/library/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<ResourceView> edit(
            @PathVariable long id,
            @RequestPart Edit details,
            @RequestPart(required = false) MultipartFile source)
            throws IOException {
        return ApiResponse.success(
                service.edit(id, details, source == null ? null : upload(source)));
    }

    @PostMapping("/library/{id}/generation")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public ApiResponse<ResourceView> generate(@PathVariable long id, @RequestBody Command request) {
        if ("CANCEL".equals(request.action()))
            return ApiResponse.success(service.cancelGeneration(id, request.version()));
        return ApiResponse.success(service.generate(id, request.version(), false));
    }

    @PostMapping("/library/{id}/practical-generation")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public ApiResponse<ResourceView> practicalGeneration(
            @PathVariable long id, @RequestBody Command request) {
        return ApiResponse.success(service.generatePractical(id, request.version()));
    }

    @PostMapping("/library/{id}/generation/retry")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public ApiResponse<ResourceView> retry(@PathVariable long id, @RequestBody Command request) {
        return ApiResponse.success(service.generate(id, request.version(), true));
    }

    @PostMapping("/library/{id}/review")
    public ApiResponse<ResourceView> review(@PathVariable long id, @RequestBody Command request) {
        return ApiResponse.success(service.review(id, request));
    }

    @GetMapping("/library/{id}/versions/{version}/media/{kind}")
    public ResponseEntity<Resource> staffMedia(
            @PathVariable long id, @PathVariable int version, @PathVariable String kind) {
        return serve(service.staffMedia(id, version, kind));
    }

    @GetMapping("/programs/{program}/usages")
    public ApiResponse<List<Usage>> usages(@PathVariable long program) {
        return ApiResponse.success(service.usages(program));
    }

    @PostMapping("/programs/{program}/usages")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<Usage> attach(@PathVariable long program, @RequestBody Attach request) {
        return ApiResponse.success(service.attach(program, request));
    }

    @PostMapping("/programs/{program}/usages/{id}/decision")
    public ApiResponse<Usage> usageDecision(
            @PathVariable long program, @PathVariable long id, @RequestBody Command request) {
        return ApiResponse.success(service.usageDecision(program, id, request));
    }

    @GetMapping("/learner/{program}")
    public ApiResponse<List<LearnerUsage>> learnerUsages(@PathVariable long program) {
        return ApiResponse.success(service.learnerUsages(program));
    }

    @GetMapping("/learner/{program}/{usage}")
    public ApiResponse<LearnerResource> learn(
            @PathVariable long program, @PathVariable long usage) {
        return ApiResponse.success(service.learn(program, usage));
    }

    @GetMapping("/learner/{program}/{usage}/media/{kind}")
    public ResponseEntity<Resource> learnerMedia(
            @PathVariable long program, @PathVariable long usage, @PathVariable String kind) {
        return serve(service.learnerMedia(program, usage, kind));
    }

    @PostMapping("/learner/{program}/{usage}/progress")
    public ApiResponse<Progress> progress(
            @PathVariable long program, @PathVariable long usage, @RequestBody Activity input) {
        return ApiResponse.success(service.progress(program, usage, input));
    }

    @PostMapping("/learner/{program}/{usage}/attempts")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<Attempt> attempt(@PathVariable long program, @PathVariable long usage) {
        return ApiResponse.success(service.startAttempt(program, usage));
    }

    @GetMapping("/learner/{program}/{usage}/attempts/{id}")
    public ApiResponse<Attempt> readAttempt(
            @PathVariable long program, @PathVariable long usage, @PathVariable long id) {
        return ApiResponse.success(service.attempt(program, usage, id));
    }

    @PostMapping("/learner/{program}/{usage}/attempts/{id}/submit")
    public ApiResponse<AttemptResult> submit(
            @PathVariable long program,
            @PathVariable long usage,
            @PathVariable long id,
            @RequestBody Answers input) {
        return ApiResponse.success(service.submit(program, usage, id, input));
    }

    @GetMapping("/learner/{program}/{usage}/attempts/{id}/result")
    public ApiResponse<AttemptResult> result(
            @PathVariable long program, @PathVariable long usage, @PathVariable long id) {
        return ApiResponse.success(service.result(program, usage, id));
    }

    @GetMapping("/learner/{program}/{usage}/attempts")
    public ApiResponse<QuizHistory> history(
            @PathVariable long program,
            @PathVariable long usage,
            @RequestParam(defaultValue = "0") int page) {
        return ApiResponse.success(service.history(program, usage, page));
    }

    private Upload upload(MultipartFile file) throws IOException {
        if (file.getSize() > LearningResourceService.MAX_SOURCE_BYTES)
            throw new TrainingFailure(
                    413, "DOCUMENT_TOO_LARGE", "The source PDF must not exceed 2 MB.");
        return new Upload(file.getOriginalFilename(), file.getBytes());
    }

    private ResponseEntity<Resource> serve(Media media) {
        var headers =
                ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(media.type()))
                        .cacheControl(CacheControl.noStore())
                        .header("X-Content-Type-Options", "nosniff")
                        .header("Content-Security-Policy", "sandbox");
        if (MediaType.APPLICATION_PDF_VALUE.equals(media.type()))
            headers.header(
                    HttpHeaders.CONTENT_DISPOSITION,
                    ContentDisposition.attachment()
                            .filename(media.filename(), StandardCharsets.UTF_8)
                            .build()
                            .toString());
        return headers.body(media.resource());
    }
}
