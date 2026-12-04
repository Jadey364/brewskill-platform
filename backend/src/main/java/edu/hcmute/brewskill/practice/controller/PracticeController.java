package edu.hcmute.brewskill.practice.controller;

import edu.hcmute.brewskill.common.response.ApiResponse;
import edu.hcmute.brewskill.practice.dto.*;
import edu.hcmute.brewskill.practice.service.PracticeFailure;
import edu.hcmute.brewskill.practice.service.PracticeService;
import java.io.IOException;
import java.util.List;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/practice")
public class PracticeController {
    private final PracticeService practice;

    public PracticeController(PracticeService practice) {
        this.practice = practice;
    }

    private MediaUpload upload(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) return null;
        return new MediaUpload(file.getContentType(), file.getSize(), file.getInputStream());
    }

    @PostMapping(path = "/evidence", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<PracticeEvidenceView> submit(
            @RequestParam long skillId,
            @RequestParam(required = false) String notes,
            @RequestPart(name = "file", required = false) MultipartFile file)
            throws IOException {
        return ApiResponse.success(practice.submitEvidence(skillId, notes, upload(file)));
    }

    @PostMapping(path = "/drafts", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<PracticeEvidenceView> saveDraft(
            @RequestParam long skillId,
            @RequestParam(required = false) String notes,
            @RequestPart(name = "file", required = false) MultipartFile file)
            throws IOException {
        return ApiResponse.success(practice.saveDraft(skillId, notes, upload(file)));
    }

    @GetMapping("/drafts")
    public ApiResponse<List<PracticeEvidenceView>> listDrafts() {
        return ApiResponse.success(practice.listDrafts());
    }

    @PutMapping(path = "/drafts/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<PracticeEvidenceView> updateDraft(
            @PathVariable long id,
            @RequestParam(required = false) String notes,
            @RequestPart(name = "file", required = false) MultipartFile file)
            throws IOException {
        return ApiResponse.success(practice.updateDraft(id, notes, upload(file)));
    }

    @PostMapping("/drafts/{id}/submit")
    public ApiResponse<PracticeEvidenceView> submitDraft(@PathVariable long id) {
        return ApiResponse.success(practice.submitDraft(id));
    }

    @DeleteMapping("/drafts/{id}")
    public ApiResponse<Void> deleteDraft(@PathVariable long id) {
        practice.deleteDraft(id);
        return ApiResponse.success(null);
    }

    @GetMapping("/history")
    public ApiResponse<List<PracticeEvidenceView>> history() {
        return ApiResponse.success(practice.listHistory());
    }

    @GetMapping("/evidence/{id}/media")
    public ResponseEntity<byte[]> media(@PathVariable long id) {
        EvidenceMedia content = practice.media(id);
        String extension = "video/mp4".equals(content.contentType()) ? ".mp4" : ".jpg";
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(content.contentType()))
                .cacheControl(CacheControl.noStore())
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"evidence-" + id + extension + "\"")
                .body(content.content());
    }

    @GetMapping("/pending")
    public ApiResponse<List<PendingEvidenceView>> listPending() {
        return ApiResponse.success(practice.listPendingEvidence());
    }

    @GetMapping("/pending/{id}")
    public ApiResponse<PendingEvidenceView> getPending(@PathVariable Long id) {
        PendingEvidenceView view = practice.getPendingEvidenceWithCriteria(id);
        if (view == null)
            throw new PracticeFailure(404, "NOT_FOUND", "Evidence not found or already assessed.");
        return ApiResponse.success(view);
    }
}
