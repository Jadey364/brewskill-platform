package edu.hcmute.brewskill.assessment.controller;

import edu.hcmute.brewskill.assessment.service.AssessmentFailure;
import edu.hcmute.brewskill.common.response.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@org.springframework.core.annotation.Order(-1)
@RestControllerAdvice(assignableTypes = AssessmentController.class)
public class AssessmentExceptionHandler {
    @ExceptionHandler(AssessmentFailure.class)
    public ResponseEntity<ErrorResponse> handleFailure(
            AssessmentFailure ex, HttpServletRequest request) {
        return ResponseEntity.status(ex.getStatus())
                .body(ErrorResponse.of(ex.getCode(), ex.getMessage(), request.getRequestURI()));
    }
}
