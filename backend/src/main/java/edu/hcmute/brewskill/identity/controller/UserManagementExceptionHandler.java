package edu.hcmute.brewskill.identity.controller;

import edu.hcmute.brewskill.common.response.ErrorResponse;
import edu.hcmute.brewskill.identity.service.UserManagementFailure;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@Order(-1)
@RestControllerAdvice(assignableTypes = UserManagementController.class)
public class UserManagementExceptionHandler {
    @ExceptionHandler(UserManagementFailure.class)
    public ResponseEntity<ErrorResponse> failure(
            UserManagementFailure failure, HttpServletRequest request) {
        return ResponseEntity.status(failure.status())
                .body(
                        ErrorResponse.of(
                                failure.code(), failure.getMessage(), request.getRequestURI()));
    }

    @ExceptionHandler({
        HttpMessageNotReadableException.class,
        MethodArgumentTypeMismatchException.class,
        MethodArgumentNotValidException.class
    })
    public ResponseEntity<ErrorResponse> invalid(HttpServletRequest request) {
        return ResponseEntity.badRequest()
                .body(
                        ErrorResponse.of(
                                "VALIDATION_ERROR",
                                "The request is invalid.",
                                request.getRequestURI()));
    }
}
