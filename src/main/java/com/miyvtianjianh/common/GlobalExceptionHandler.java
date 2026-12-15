package com.miyvtianjianh.common;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Void>> handleBusiness(BusinessException e) {
        log.warn("BusinessException code={}, msg={}", e.getCode(), e.getMessage());
        HttpStatus status = ErrorCode.resolveHttpStatus(e.getCode());
        return ResponseEntity.status(status).body(ApiResponse.error(e.getCode(), e.getMessage()));
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class})
    public ResponseEntity<ApiResponse<Object>> handleValidation(Exception e) {
        List<FieldError> errors;
        if (e instanceof MethodArgumentNotValidException) {
            errors = ((MethodArgumentNotValidException) e).getBindingResult().getFieldErrors();
        } else {
            errors = ((BindException) e).getBindingResult().getFieldErrors();
        }
        List<Map<String, String>> fields = errors.stream().map(err -> {
            Map<String, String> m = new HashMap<>();
            m.put("name", err.getField());
            m.put("reason", err.getDefaultMessage());
            return m;
        }).collect(Collectors.toList());
        Map<String, Object> data = new HashMap<>();
        data.put("fields", fields);
        log.warn("Validation error: {}", fields);
        return ResponseEntity.status(ErrorCode.PARAM_INVALID.httpStatus)
                .body(ApiResponse.error(ErrorCode.PARAM_INVALID, data));
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MissingServletRequestParameterException.class})
    public ResponseEntity<ApiResponse<Void>> handleBadRequest(Exception e) {
        log.warn("Bad request: {}", e.getMessage());
        return ResponseEntity.status(ErrorCode.PARAM_INVALID.httpStatus)
                .body(ApiResponse.error(ErrorCode.PARAM_INVALID));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleFallback(Exception e) {
        log.error("Unhandled exception", e);
        return ResponseEntity.status(ErrorCode.SERVER_ERROR.httpStatus)
                .body(ApiResponse.error(ErrorCode.SERVER_ERROR));
    }
}