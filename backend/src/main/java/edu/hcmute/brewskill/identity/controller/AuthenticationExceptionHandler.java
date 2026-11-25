package edu.hcmute.brewskill.identity.controller;

import edu.hcmute.brewskill.common.response.ErrorResponse;
import edu.hcmute.brewskill.identity.service.AuthenticationFailure;
import edu.hcmute.brewskill.identity.service.RateLimitFailure;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Order(0)
@RestControllerAdvice
public class AuthenticationExceptionHandler {
    @ExceptionHandler(AuthenticationFailure.class)
    public ResponseEntity<ErrorResponse> authenticationFailure(
            AuthenticationFailure failure, HttpServletRequest request) {
        var response = ResponseEntity.status(failure.status());
        if (failure instanceof RateLimitFailure limited)
            response.header("Retry-After", Long.toString(limited.retryAfterSeconds()));
        return response.body(
                ErrorResponse.of(failure.code(), failure.getMessage(), request.getRequestURI()));
    }
}
