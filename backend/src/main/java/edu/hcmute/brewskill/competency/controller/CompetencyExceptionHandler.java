package edu.hcmute.brewskill.competency.controller;

import edu.hcmute.brewskill.common.response.ErrorResponse;
import edu.hcmute.brewskill.competency.service.CompetencyFailure;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@Order(-1)
@RestControllerAdvice(assignableTypes = CompetencyController.class)
public class CompetencyExceptionHandler {
    @ExceptionHandler(CompetencyFailure.class)
    public ResponseEntity<ErrorResponse> failure(
            CompetencyFailure failure, HttpServletRequest request) {
        return ResponseEntity.status(failure.status())
                .body(
                        ErrorResponse.of(
                                failure.code(), failure.getMessage(), request.getRequestURI()));
    }

    @ExceptionHandler({
        HttpMessageNotReadableException.class,
        MissingServletRequestParameterException.class,
        MethodArgumentTypeMismatchException.class
    })
    public ResponseEntity<ErrorResponse> invalid(HttpServletRequest request) {
        return ResponseEntity.badRequest()
                .body(
                        ErrorResponse.of(
                                "VALIDATION_ERROR",
                                "Please fill out all required fields.",
                                request.getRequestURI()));
    }
}
