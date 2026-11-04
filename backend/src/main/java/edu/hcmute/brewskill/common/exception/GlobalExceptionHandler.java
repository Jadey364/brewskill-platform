package edu.hcmute.brewskill.common.exception;

import edu.hcmute.brewskill.common.response.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler({
        MethodArgumentNotValidException.class,
        HttpMessageNotReadableException.class
    })
    public ResponseEntity<ErrorResponse> invalidRequest(HttpServletRequest request) {
        return ResponseEntity.badRequest()
                .body(
                        ErrorResponse.of(
                                "VALIDATION_ERROR",
                                "The request is invalid.",
                                request.getRequestURI()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> unexpected(
            Exception exception, HttpServletRequest request) {
        log.error("Unhandled request failure", exception);
        return ResponseEntity.internalServerError()
                .body(
                        ErrorResponse.of(
                                "INTERNAL_SERVER_ERROR",
                                "An unexpected error occurred.",
                                request.getRequestURI()));
    }
}
