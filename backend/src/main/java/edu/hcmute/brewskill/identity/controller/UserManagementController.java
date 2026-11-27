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
            @RequestParam(required = false) String status) {
        return ApiResponse.success(accounts.directory(page, size, search, role, status));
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
        return ApiResponse.success(accounts.changeStatus(id, input.version(), true));
    }

    @PostMapping("/{id}/unlock")
    public ApiResponse<UserAccountView> unlock(
            @PathVariable Long id, @Valid @RequestBody AccountStatusChange input) {
        return ApiResponse.success(accounts.changeStatus(id, input.version(), false));
    }
}
