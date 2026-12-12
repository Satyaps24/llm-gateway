package com.portfolio.llmgateway;

import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleValidationError(
            MethodArgumentNotValidException exception
    ) {
        String message = "Invalid request";
        List<FieldError> fieldErrors = exception.getBindingResult().getFieldErrors();

        if (!fieldErrors.isEmpty()) {
            String firstMessage = fieldErrors.getFirst().getDefaultMessage();

            if (firstMessage != null) {
                message = firstMessage;
            }
        }
        return Map.of("error", message);
    }

    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(HttpStatus.BAD_GATEWAY)
    public Map<String, String> handleProviderFailure(
            IllegalStateException exception
    ) {
        return Map.of(
                "error",
                "Both AI providers are currently unavailable. Please try again later."
        );
    }
}
