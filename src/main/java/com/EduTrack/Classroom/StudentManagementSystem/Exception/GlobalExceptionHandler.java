package com.EduTrack.Classroom.StudentManagementSystem.Exception;


import com.EduTrack.Classroom.StudentManagementSystem.response.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.HashMap;
import java.util.Map;


@ControllerAdvice
public class GlobalExceptionHandler
{
   @ExceptionHandler(StudentNotFoundException.class)
    public ResponseEntity<ApiResponse<String>> handleStudentNotFound(StudentNotFoundException ex)
   {
       return new ResponseEntity<>(ApiResponse.failure(ex.getMessage(), null), HttpStatus.NOT_FOUND);
   }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Map<String, String>>> handleValidationException(MethodArgumentNotValidException ex)
    {
        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(error ->
        {
            errors.put(error.getField(), error.getDefaultMessage());
        });

        return new ResponseEntity<>(
                ApiResponse.failure("Validation Failed", errors),
                HttpStatus.BAD_REQUEST
        );
    }

    @ExceptionHandler(DuplicateEmailException.class)
    public ResponseEntity<ApiResponse<String>> handleDuplicateEmail(DuplicateEmailException ex)
    {
        return new ResponseEntity<>(ApiResponse.failure(ex.getMessage(),null),HttpStatus.BAD_REQUEST);

    }

    @ExceptionHandler(BatchNotFoundException.class)
    public ResponseEntity<ApiResponse<String>> handleBatchNotFound(BatchNotFoundException ex)
    {
        return new ResponseEntity<>(ApiResponse.failure(ex.getMessage(),null),HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(DuplicateBatchException.class)
    public ResponseEntity<ApiResponse<String>> handleDuplicateBatch(DuplicateBatchException ex)
    {
        return  new ResponseEntity<>(ApiResponse.failure(ex.getMessage(),null),HttpStatus.BAD_REQUEST);
    }

    // Triggered by @PreAuthorize when a user doesn't have the required role
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<String>> handleAccessDenied(AccessDeniedException ex)
    {
        return new ResponseEntity<>(
                ApiResponse.failure("Access denied: you don't have permission to perform this action", null),
                HttpStatus.FORBIDDEN   // 403
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<String>> handleGenericException(Exception ex)
    {
        return new ResponseEntity<>(
                ApiResponse.failure("An unexpected error occurred: " + ex.getMessage(), null),
                HttpStatus.INTERNAL_SERVER_ERROR
        );
    }

}
