package com.portfolio.exceptions;


import com.portfolio.domain.dto.api.resonses.ErrorResponse;
import com.portfolio.exceptions.exception.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.validation.FieldError;

@RestControllerAdvice
public class GlobalExceptionHandler {

    //  custom exceptions
    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleUserNotFound(UserNotFoundException ex, HttpServletRequest request) {
        return buildErrorResponse(ex, "USER_NOT_FOUND", HttpStatus.NOT_FOUND, request);
    }

    @ExceptionHandler(ProfileNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleProfileNotFound(ProfileNotFoundException ex, HttpServletRequest request) {
        return buildErrorResponse(ex, "PROFILE_NOT_FOUND", HttpStatus.NOT_FOUND, request);
    }

    @ExceptionHandler(DuplicateUserException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateUser(DuplicateUserException ex, HttpServletRequest request) {
        return buildErrorResponse(ex, "DUPLICATE_USER", HttpStatus.CONFLICT, request);
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleInvalidCredentials(InvalidCredentialsException ex, HttpServletRequest request) {
        return buildErrorResponse(ex, "INVALID_CREDENTIALS", HttpStatus.UNAUTHORIZED, request);
    }

    @ExceptionHandler(ProfileUpdateFailedException.class)
    public ResponseEntity<ErrorResponse> handleProfileUpdateFailed(ProfileUpdateFailedException ex, HttpServletRequest request) {
        return buildErrorResponse(ex, "PROFILE_UPDATE_FAILED", HttpStatus.BAD_REQUEST, request);
    }

    @ExceptionHandler(RoleNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleRoleNotFound(RoleNotFoundException ex, HttpServletRequest request) {
        return buildErrorResponse(ex, "ROLE_NOT_FOUND", HttpStatus.NOT_FOUND, request);
    }

    // Handle validation errors (for DTOs like ProfileEditRequestDto)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationExceptions(MethodArgumentNotValidException ex, HttpServletRequest request) {
        List<String> details = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.toList());

        ErrorResponse error = ErrorResponse.builder()
                .message("Validation failed")
                .errorCode("VALIDATION_ERROR")
                .timestamp(Instant.now())
                .details(details)
                .status(HttpStatus.BAD_REQUEST.value())
                .path(request.getRequestURI())
                .build();

        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    // Handle all public exceptions (fallback)
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGlobalException(Exception ex, HttpServletRequest request) {
        return buildErrorResponse(ex, "INTERNAL_SERVER_ERROR", HttpStatus.INTERNAL_SERVER_ERROR, request);
    }

    // Helper method for creating ErrorResponse
    private ResponseEntity<ErrorResponse> buildErrorResponse(Exception ex, String errorCode, HttpStatus status, HttpServletRequest request) {
        ErrorResponse error = ErrorResponse.builder()
                .message(ex.getMessage())
                .errorCode(errorCode)
                .timestamp(Instant.now())
                .details(List.of(ex.getLocalizedMessage()))
                .status(status.value())
                .path(request.getRequestURI())
                .build();

        return new ResponseEntity<>(error, status);
    }
}