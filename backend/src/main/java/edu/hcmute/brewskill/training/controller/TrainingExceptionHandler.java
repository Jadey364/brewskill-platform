package edu.hcmute.brewskill.training.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import edu.hcmute.brewskill.common.response.ErrorResponse;
import edu.hcmute.brewskill.competency.service.CompetencyFailure;
import edu.hcmute.brewskill.identity.service.AuthenticationFailure;
import edu.hcmute.brewskill.training.service.TrainingFailure;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@Order(-1)
@RestControllerAdvice(
        assignableTypes = {
            TrainingProgramController.class,
            MyTrainingProgramController.class,
            AssignmentNoticeController.class,
            TrainingMaterialController.class,
            TrainingProgressController.class,
            LearningResourceController.class
        })
public class TrainingExceptionHandler {
    private ResponseEntity<ErrorResponse> error(
            int status, String code, String message, HttpServletRequest request) {
        return ResponseEntity.status(status)
                .body(ErrorResponse.of(code, message, request.getRequestURI()));
    }

    @ExceptionHandler(TrainingFailure.class)
    public ResponseEntity<ErrorResponse> failure(
            TrainingFailure failure, HttpServletRequest request) {
        return error(failure.status(), failure.code(), failure.getMessage(), request);
    }

    @ExceptionHandler(AuthenticationFailure.class)
    public ResponseEntity<ErrorResponse> identity(
            AuthenticationFailure failure, HttpServletRequest request) {
        return error(failure.status(), failure.code(), failure.getMessage(), request);
    }

    @ExceptionHandler(CompetencyFailure.class)
    public ResponseEntity<ErrorResponse> competency(
            CompetencyFailure failure, HttpServletRequest request) {
        return error(failure.status(), failure.code(), failure.getMessage(), request);
    }

    @ExceptionHandler({
        JsonProcessingException.class,
        HttpMessageNotReadableException.class,
        MethodArgumentTypeMismatchException.class,
        org.springframework.web.bind.ServletRequestBindingException.class
    })
    public ResponseEntity<ErrorResponse> invalid(HttpServletRequest request) {
        String message =
                request.getRequestURI().contains("/learning/")
                        ? "The learning request is invalid."
                        : "The program request is invalid.";
        return error(400, "VALIDATION_ERROR", message, request);
    }
}
