package edu.hcmute.brewskill.practice.controller;

import edu.hcmute.brewskill.common.response.ErrorResponse;
import edu.hcmute.brewskill.practice.service.PracticeFailure;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = PracticeController.class)
public class PracticeExceptionHandler {
    @ExceptionHandler(PracticeFailure.class)
    public ResponseEntity<ErrorResponse> handleFailure(
            PracticeFailure ex, HttpServletRequest request) {
        return ResponseEntity.status(ex.getStatus())
                .body(ErrorResponse.of(ex.getCode(), ex.getMessage(), request.getRequestURI()));
    }
}
