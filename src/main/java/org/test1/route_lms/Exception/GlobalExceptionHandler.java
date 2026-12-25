package org.test1.route_lms.Exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.test1.route_lms.dto.ErrorResponse;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler({HttpClientErrorException.class})
    public ResponseEntity<ErrorResponse> handleException(HttpClientErrorException ex, HttpServletRequest request) {
        log.warn("HTTP client error: {}", ex.getMessage());
        return new ResponseEntity<>(
                ErrorResponse.builder()
                        .timestamp(LocalDateTime.now())
                        .message(ex.getMessage())
                        .status(ex.getStatusCode())
                        .path(request.getRequestURI())
                        .error(request.getMethod())
                        .build(),
                ex.getStatusCode());
    }

    @ExceptionHandler({Exception.class})
    public ResponseEntity<ErrorResponse> handleValidationException(Exception  ex, HttpServletRequest request) {
        String message;
        HttpStatus status;
        switch (ex) {
            case MethodArgumentNotValidException e -> {
                message = e.getBindingResult().getFieldErrors()
                        .stream()
                        .map(error -> error.getField() + ": " + error.getDefaultMessage())
                        .collect(Collectors.joining(", "));
                status = HttpStatus.BAD_REQUEST;
            }
            case ConstraintViolationException e -> {
                message = e.getConstraintViolations()
                        .stream()
                        .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                        .collect(Collectors.joining(", "));
                status = HttpStatus.BAD_REQUEST;
            }
            case HandlerMethodValidationException e -> {
                message = e.getMessage();
                status = HttpStatus.BAD_REQUEST;
            }
            case MissingServletRequestParameterException e->{
                message = "Missing required parameter: " + e.getParameterName();
                status = HttpStatus.BAD_REQUEST;
            }
            case MethodArgumentTypeMismatchException e -> {
                message = "Invalid value for parameter '" + e.getName() +
                        "': expected " + (e.getRequiredType() != null
                        ? e.getRequiredType().getSimpleName() : "unknown type");
                status = HttpStatus.BAD_REQUEST;
            }
            case HttpMessageNotReadableException e -> {
                message = "Invalid request body: malformed JSON or incorrect data types";
                status = HttpStatus.BAD_REQUEST;
            }
            case HttpRequestMethodNotSupportedException e -> {
                message = "HTTP method not supported: " + e.getMethod();
                status = HttpStatus.METHOD_NOT_ALLOWED;
            }
            default -> {
                message = "failed: " + ex.getClass().getSimpleName();
                status = HttpStatus.INTERNAL_SERVER_ERROR;
            }
        }

        log.warn("failed: {}", message);

        return new ResponseEntity<>(
                ErrorResponse.builder()
                        .timestamp(LocalDateTime.now())
                        .message(message)
                        .status(status)
                        .path(request.getRequestURI())
                        .error(request.getMethod())
                        .build(),
                status);
    }

}
