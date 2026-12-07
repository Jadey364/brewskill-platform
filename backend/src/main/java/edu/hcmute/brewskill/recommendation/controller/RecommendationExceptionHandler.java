package edu.hcmute.brewskill.recommendation.controller;

import edu.hcmute.brewskill.analytics.service.AnalyticsFailure;
import edu.hcmute.brewskill.common.response.ErrorResponse;
import edu.hcmute.brewskill.identity.service.AuthenticationFailure;
import edu.hcmute.brewskill.recommendation.service.RecommendationFailure;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@Order(-1)
@RestControllerAdvice(assignableTypes = RecommendationController.class)
public class RecommendationExceptionHandler {
    private ResponseEntity<ErrorResponse> error(
            int status, String code, String message, HttpServletRequest request) {
        return ResponseEntity.status(status)
                .body(ErrorResponse.of(code, message, request.getRequestURI()));
    }

    @ExceptionHandler(RecommendationFailure.class)
    public ResponseEntity<ErrorResponse> failure(
            RecommendationFailure failure, HttpServletRequest request) {
        return error(failure.status(), failure.code(), failure.getMessage(), request);
    }

    @ExceptionHandler(AnalyticsFailure.class)
    public ResponseEntity<ErrorResponse> analytics(
            AnalyticsFailure failure, HttpServletRequest request) {
        return error(failure.status(), failure.code(), failure.getMessage(), request);
    }

    @ExceptionHandler(AuthenticationFailure.class)
    public ResponseEntity<ErrorResponse> identity(
            AuthenticationFailure failure, HttpServletRequest request) {
        return error(failure.status(), failure.code(), failure.getMessage(), request);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> invalid(HttpServletRequest request) {
        return error(400, "VALIDATION_ERROR", "The recommendation request is invalid.", request);
    }
}
