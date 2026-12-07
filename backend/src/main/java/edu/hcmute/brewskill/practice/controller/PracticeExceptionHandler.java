package edu.hcmute.brewskill.practice.controller;

import edu.hcmute.brewskill.common.response.ErrorResponse;
import edu.hcmute.brewskill.practice.service.PracticeFailure;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;

@Order(-1)
@RestControllerAdvice
public class PracticeExceptionHandler {

    @ExceptionHandler(PracticeFailure.class)
    public ResponseEntity<ErrorResponse> handleFailure(
            PracticeFailure ex, HttpServletRequest request) {
        return ResponseEntity.status(ex.getStatus())
                .body(ErrorResponse.of(ex.getCode(), ex.getMessage(), request.getRequestURI()));
    }

    @ExceptionHandler(edu.hcmute.brewskill.training.service.TrainingFailure.class)
    public org.springframework.http.ResponseEntity<
                    edu.hcmute.brewskill.common.response.ErrorResponse>
            trainingScope(
                    edu.hcmute.brewskill.training.service.TrainingFailure failure,
                    jakarta.servlet.http.HttpServletRequest request) {
        return org.springframework.http.ResponseEntity.status(failure.status())
                .body(
                        edu.hcmute.brewskill.common.response.ErrorResponse.of(
                                failure.code(), failure.getMessage(), request.getRequestURI()));
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorResponse> tooLarge(HttpServletRequest request) {
        return ResponseEntity.status(413)
                .body(
                        ErrorResponse.of(
                                "INVALID_MEDIA",
                                "Invalid file type or file size exceeds the allowed limit.",
                                request.getRequestURI()));
    }

    @ExceptionHandler({
        MultipartException.class,
        MissingServletRequestParameterException.class,
        MethodArgumentTypeMismatchException.class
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
