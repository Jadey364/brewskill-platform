package edu.hcmute.brewskill.certification.controller;

import edu.hcmute.brewskill.certification.service.CertificateFailure;
import edu.hcmute.brewskill.common.response.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = CertificateController.class)
public class CertificateExceptionHandler {
    @ExceptionHandler(CertificateFailure.class)
    public ResponseEntity<ErrorResponse> handleFailure(
            CertificateFailure ex, HttpServletRequest request) {
        return ResponseEntity.status(ex.getStatus())
                .body(ErrorResponse.of(ex.getCode(), ex.getMessage(), request.getRequestURI()));
    }
}
