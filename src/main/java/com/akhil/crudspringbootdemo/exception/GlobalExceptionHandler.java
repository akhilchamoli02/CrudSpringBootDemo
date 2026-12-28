package com.akhil.crudspringbootdemo.exception;

import com.akhil.crudspringbootdemo.dto.ExceptionDto;
import com.akhil.crudspringbootdemo.dto.ValidationExceptionDto;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * @author akhil
 **/

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ExceptionDto> handleResourceNotFoundException(Exception ex, HttpServletRequest httpServletRequest){
        return ResponseEntity.
                status(HttpStatus.NOT_FOUND).
                body(new ExceptionDto(
                        LocalDateTime.now(),
                        HttpStatus.NOT_FOUND.value(),
                        HttpStatus.NOT_FOUND.getReasonPhrase(),
                        ex.getMessage(),
                        httpServletRequest.getRequestURI()
                ));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ExceptionDto> handleGenericExceptions(Exception ex, HttpServletRequest httpServletRequest){
        return ResponseEntity.
                status(HttpStatus.INTERNAL_SERVER_ERROR).
                body(new ExceptionDto(
                        LocalDateTime.now(),
                        HttpStatus.INTERNAL_SERVER_ERROR.value(),
                        HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(),
                        "Something Went Wrong!! Please try again later",
                        httpServletRequest.getRequestURI()
                ));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ValidationExceptionDto> handleMethodArgumentNotValidException(MethodArgumentNotValidException ex,
                                                                                        HttpServletRequest httpServletRequest){
        Map<String, String> validationErrors = new HashMap<>();

        ex.getBindingResult().getFieldErrors()
                .forEach(error ->
                        validationErrors.put(error.getField(), error.getDefaultMessage()));

        return ResponseEntity.
                status(HttpStatus.BAD_REQUEST).
                body(new ValidationExceptionDto(
                        LocalDateTime.now(),
                        HttpStatus.BAD_REQUEST.value(),
                        HttpStatus.BAD_REQUEST.getReasonPhrase(),
                        "Validation Failed!!",
                        httpServletRequest.getRequestURI(),
                        validationErrors
                ));
    }

}
