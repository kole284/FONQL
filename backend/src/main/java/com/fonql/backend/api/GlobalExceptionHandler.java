package com.fonql.backend.api;

import com.fonql.backend.query.OracleQueryException;
import com.fonql.backend.query.SqlValidationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(SqlValidationException.class)
    public ResponseEntity<ApiError> handleValidation(SqlValidationException exception) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ApiError("Greška u SQL upitu", exception.getMessage()));
    }

    @ExceptionHandler(OracleQueryException.class)
    public ResponseEntity<ApiError> handleOracle(OracleQueryException exception) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ApiError("Greška u SQL upitu", exception.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleRequestValidation(MethodArgumentNotValidException exception) {
        String details = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .findFirst()
                .map(FieldError::getDefaultMessage)
                .orElse("Zahtev nije validan.");

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ApiError("Neispravan zahtev", details));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleUnexpected(Exception exception) {
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiError("Neočekivana greška na backendu", "Pokušaj ponovo kasnije."));
    }
}
