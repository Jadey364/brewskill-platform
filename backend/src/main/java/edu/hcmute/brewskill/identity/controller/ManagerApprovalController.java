package edu.hcmute.brewskill.identity.controller;

import edu.hcmute.brewskill.common.response.ApiResponse;
import edu.hcmute.brewskill.identity.dto.ManagerRequestView;
import edu.hcmute.brewskill.identity.service.ManagerApprovalService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth/manager-requests")
public class ManagerApprovalController {
    private final ManagerApprovalService approvals;

    public ManagerApprovalController(ManagerApprovalService approvals) {
        this.approvals = approvals;
    }

    @GetMapping
    public ApiResponse<List<ManagerRequestView>> pending(
            @RequestParam(defaultValue = "0") int page) {
        return ApiResponse.success(approvals.pending(page));
    }

    @PostMapping("/{id}/approve")
    public ApiResponse<ManagerRequestView> approve(@PathVariable Long id) {
        return ApiResponse.success(approvals.review(id, true, null));
    }

    @PostMapping("/{id}/reject")
    public ApiResponse<ManagerRequestView> reject(
            @PathVariable Long id, @Valid @RequestBody ReviewReason input) {
        return ApiResponse.success(approvals.review(id, false, input.reason()));
    }

    public record ReviewReason(@Size(max = 500) String reason) {}
}
