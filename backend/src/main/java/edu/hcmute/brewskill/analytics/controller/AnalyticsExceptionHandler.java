package edu.hcmute.brewskill.analytics.controller;

import edu.hcmute.brewskill.analytics.service.AnalyticsFailure;
import edu.hcmute.brewskill.common.response.ErrorResponse;
import edu.hcmute.brewskill.identity.service.AuthenticationFailure;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@Order(-1)
@RestControllerAdvice(assignableTypes = AnalyticsController.class)
public class AnalyticsExceptionHandler {
    private ResponseEntity<ErrorResponse> error(
            int status, String code, String message, HttpServletRequest request) {
        return ResponseEntity.status(status)
                .body(ErrorResponse.of(code, message, request.getRequestURI()));
    }

    @ExceptionHandler(AnalyticsFailure.class)
    public ResponseEntity<ErrorResponse> failure(
            AnalyticsFailure failure, HttpServletRequest request) {
        return error(failure.status(), failure.code(), failure.getMessage(), request);
    }

    @ExceptionHandler(AuthenticationFailure.class)
    public ResponseEntity<ErrorResponse> identity(
            AuthenticationFailure failure, HttpServletRequest request) {
        return error(failure.status(), failure.code(), failure.getMessage(), request);
    }

    @ExceptionHandler({
        HttpMessageNotReadableException.class,
        MissingServletRequestParameterException.class,
        MethodArgumentTypeMismatchException.class
    })
    public ResponseEntity<ErrorResponse> invalid(HttpServletRequest request) {
        return error(400, "VALIDATION_ERROR", "The analytics request is invalid.", request);
    }
}
