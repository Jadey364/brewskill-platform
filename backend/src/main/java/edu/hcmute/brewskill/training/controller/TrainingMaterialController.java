package edu.hcmute.brewskill.training.controller;

import edu.hcmute.brewskill.common.response.ApiResponse;
import edu.hcmute.brewskill.training.dto.*;
import edu.hcmute.brewskill.training.service.*;
import edu.hcmute.brewskill.training.storage.PrivateTrainingDocuments;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.List;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/training-programs/{programId}")
public class TrainingMaterialController {
    private final TrainingMaterialService materials;
    private final com.fasterxml.jackson.databind.ObjectMapper mapper;

    public TrainingMaterialController(
            TrainingMaterialService materials, com.fasterxml.jackson.databind.ObjectMapper mapper) {
        this.materials = materials;
        this.mapper = mapper;
    }

    @GetMapping("/materials")
    public ApiResponse<List<MaterialView>> list(@PathVariable Long programId) {
        return ApiResponse.success(materials.list(programId));
    }

    @PostMapping("/materials")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<MaterialView> create(
            @PathVariable Long programId, @RequestBody com.fasterxml.jackson.databind.JsonNode body)
            throws com.fasterxml.jackson.core.JsonProcessingException {
        return ApiResponse.success(materials.save(programId, null, input(body)));
    }

    @PutMapping("/materials/{id}")
    public ApiResponse<MaterialView> edit(
            @PathVariable Long programId,
            @PathVariable Long id,
            @RequestBody com.fasterxml.jackson.databind.JsonNode body)
            throws com.fasterxml.jackson.core.JsonProcessingException {
        return ApiResponse.success(materials.save(programId, id, input(body)));
    }

    @DeleteMapping("/materials/{id}")
    public ApiResponse<Long> remove(
            @PathVariable Long programId, @PathVariable Long id, @RequestParam long version) {
        return ApiResponse.success(materials.remove(programId, id, version));
    }

    @PutMapping(value = "/materials/{id}/document", consumes = "application/pdf")
    public ApiResponse<MaterialView> upload(
            @PathVariable Long programId,
            @PathVariable Long id,
            @RequestParam long version,
            @RequestParam String filename,
            HttpServletRequest request)
            throws IOException {
        if (request.getContentLengthLong() > PrivateTrainingDocuments.MAX_BYTES)
            throw new TrainingFailure(
                    413, "DOCUMENT_TOO_LARGE", "PDF documents must not exceed 10 MB.");
        byte[] bytes = request.getInputStream().readNBytes(PrivateTrainingDocuments.MAX_BYTES + 1);
        if (bytes.length > PrivateTrainingDocuments.MAX_BYTES)
            throw new TrainingFailure(
                    413, "DOCUMENT_TOO_LARGE", "PDF documents must not exceed 10 MB.");
        return ApiResponse.success(materials.upload(programId, id, version, filename, bytes));
    }

    @GetMapping("/materials/{id}/document")
    public ResponseEntity<byte[]> download(@PathVariable Long programId, @PathVariable Long id) {
        var document = materials.download(programId, id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .cacheControl(CacheControl.noStore())
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment()
                                .filename(
                                        document.filename(),
                                        java.nio.charset.StandardCharsets.UTF_8)
                                .build()
                                .toString())
                .header("X-Content-Type-Options", "nosniff")
                .header("Content-Security-Policy", "sandbox")
                .body(document.bytes());
    }

    @PostMapping("/duplicate")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<ProgramView> duplicate(
            @PathVariable Long programId, @RequestBody com.fasterxml.jackson.databind.JsonNode body)
            throws com.fasterxml.jackson.core.JsonProcessingException {
        TrainingRequestBinding.version(body);
        TrainingRequestBinding.strings(body, "name");
        return ApiResponse.success(
                materials.duplicate(
                        programId, mapper.treeToValue(body, ProgramCommands.Duplicate.class)));
    }

    private MaterialInput input(com.fasterxml.jackson.databind.JsonNode body)
            throws com.fasterxml.jackson.core.JsonProcessingException {
        TrainingRequestBinding.version(body);
        TrainingRequestBinding.optionalId(body.get("programSkillId"));
        TrainingRequestBinding.strings(body, "title", "category", "content", "referenceUrl");
        return mapper.treeToValue(body, MaterialInput.class);
    }
}
