package edu.hcmute.brewskill.identity.controller;

import edu.hcmute.brewskill.common.response.ApiResponse;
import edu.hcmute.brewskill.identity.dto.RegistrationRequest;
import edu.hcmute.brewskill.identity.service.RegistrationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class RegistrationController {
    private final RegistrationService registration;

    public RegistrationController(RegistrationService registration) {
        this.registration = registration;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<Notice>> register(
            @Valid @RequestBody RegistrationRequest input, HttpServletRequest request) {
        registration.register(input, request.getRemoteAddr());
        return ResponseEntity.status(201)
                .body(
                        ApiResponse.success(
                                new Notice("Account created. Sign in to choose your role.")));
    }

    public record Notice(String message) {}
}
