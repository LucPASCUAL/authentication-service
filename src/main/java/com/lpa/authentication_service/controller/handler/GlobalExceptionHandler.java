package com.lpa.authentication_service.controller.handler;

import com.lpa.authentication_service.exception.*;
import com.lpa.authentication_service.exception.privilege.PrivilegeAlreadyAssociatedException;
import com.lpa.authentication_service.exception.privilege.PrivilegeIsNotUniqueException;
import com.lpa.authentication_service.exception.privilege.PrivilegeNotFoundException;
import com.lpa.authentication_service.exception.role.RoleIsNotUniqueException;
import com.lpa.authentication_service.exception.role.RoleNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


/**
  * Global exception handler for the authentication service.<br />
  * This class intercepts exceptions thrown by controllers and formats them
  * into a consistent {@link ErrorResponse} JSON structure. <br />
  * It supports:
  * <ul>
  *     <li>Validation errors from {@link MethodArgumentNotValidException}</li>
  *     <li>Custom exceptions like {@link UsernameAlreadyExistsException}</li>
  *     <li>Default handling for unknow exceptions (returns HTTP 500)</li>
  * </ul>
  */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
      * Map associating each exception class with its corresponding HTTP status.<br />
      * Exceptions not listed here default to {@link HttpStatus#INTERNAL_SERVER_ERROR}.
      */
    private static final Map<Class<? extends Exception>, HttpStatus> EXCEPTION_STATUS_MAP = Map.of(
            MethodArgumentNotValidException.class, HttpStatus.BAD_REQUEST,
            ResponseBodyIsEmptyException.class, HttpStatus.BAD_REQUEST,
            UsernameAlreadyExistsException.class, HttpStatus.BAD_REQUEST,
            RoleNotFoundException.class, HttpStatus.NOT_FOUND,
            RoleIsNotUniqueException.class, HttpStatus.CONFLICT,
            PrivilegeNotFoundException.class, HttpStatus.NOT_FOUND,
            PrivilegeIsNotUniqueException.class, HttpStatus.CONFLICT,
            PrivilegeAlreadyAssociatedException.class, HttpStatus.CONFLICT
    );

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleAllExceptions(Exception ex, HttpServletRequest request) {
        HttpStatus httpStatus = EXCEPTION_STATUS_MAP.getOrDefault(ex.getClass(), HttpStatus.INTERNAL_SERVER_ERROR);
        List<Map<String, String>> fieldsInError = new ArrayList<>();
        boolean isValidationException = false;
        if (ex instanceof MethodArgumentNotValidException validationException)
        {
            isValidationException = true;
            validationException.getBindingResult().getFieldErrors().forEach(error -> { //retrieves all fields with errors
                Map<String, String> fieldInError = new LinkedHashMap<>();
                fieldInError.put("field", error.getField());
                fieldInError.put("message", error.getDefaultMessage());
                fieldsInError.add(fieldInError);
            });
        }
        ErrorResponse jsonError = ErrorResponse.of(
                httpStatus,
                request.getMethod(),
                isValidationException ? "Validation failed" : ex.getMessage(),
                request.getRequestURI(),
                fieldsInError);
        return ResponseEntity.status(httpStatus).body(jsonError);
    }

}

