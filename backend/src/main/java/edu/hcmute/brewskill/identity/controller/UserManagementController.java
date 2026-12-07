package edu.hcmute.brewskill.identity.controller;

import edu.hcmute.brewskill.common.response.ApiResponse;
import edu.hcmute.brewskill.identity.dto.*;
import edu.hcmute.brewskill.identity.service.UserManagementService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UserManagementController {
    private final UserManagementService accounts;

    public UserManagementController(UserManagementService accounts) {
        this.accounts = accounts;
    }

    @GetMapping
    public ApiResponse<UserDirectory> directory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "id:asc") String sort) {
        return ApiResponse.success(accounts.directory(page, size, search, role, status, sort));
    }

    @GetMapping("/statistics")
    public ApiResponse<AccountStatistics> statistics() {
        return ApiResponse.success(accounts.statistics());
    }

    @GetMapping("/{id}")
    public ApiResponse<UserAccountView> details(@PathVariable Long id) {
        return ApiResponse.success(accounts.details(id));
    }

    @PostMapping("/{id}/lock")
    public ApiResponse<UserAccountView> lock(
            @PathVariable Long id, @Valid @RequestBody AccountStatusChange input) {
        return ApiResponse.success(
                accounts.changeStatus(id, input.version(), "lock", input.reason()));
    }

    @PostMapping("/{id}/unlock")
    public ApiResponse<UserAccountView> unlock(
            @PathVariable Long id, @Valid @RequestBody AccountStatusChange input) {
        return ApiResponse.success(
                accounts.changeStatus(id, input.version(), "unlock", input.reason()));
    }

    @PostMapping("/{id}/deactivate")
    public ApiResponse<UserAccountView> deactivate(
            @PathVariable Long id, @Valid @RequestBody AccountStatusChange input) {
        return ApiResponse.success(
                accounts.changeStatus(id, input.version(), "deactivate", input.reason()));
    }

    @PostMapping("/{id}/reactivate")
    public ApiResponse<UserAccountView> reactivate(
            @PathVariable Long id, @Valid @RequestBody AccountStatusChange input) {
        return ApiResponse.success(
                accounts.changeStatus(id, input.version(), "reactivate", input.reason()));
    }

    @PostMapping("/{id}/role")
    public ApiResponse<UserAccountView> role(
            @PathVariable Long id, @Valid @RequestBody AccountRoleChange input) {
        return ApiResponse.success(
                accounts.changeRole(id, input.version(), input.role(), input.reason()));
    }

    @GetMapping("/audit-logs")
    public ApiResponse<AdministrativeAuditPage> audit(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) Long actor,
            @RequestParam(required = false) Long target,
            @RequestParam(required = false) java.time.Instant from,
            @RequestParam(required = false) java.time.Instant to) {
        return ApiResponse.success(
                accounts.audit(page, size, search, action, actor, target, from, to));
    }
}
