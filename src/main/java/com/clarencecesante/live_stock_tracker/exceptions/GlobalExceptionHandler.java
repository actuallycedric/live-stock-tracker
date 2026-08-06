package com.clarencecesante.live_stock_tracker.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.LocalDateTime;

@ControllerAdvice // literally just signals that this is an exception handler
public class GlobalExceptionHandler {

    @ExceptionHandler // signals that this is a method to intercept ResourceNotFoundExceptions
    public ResponseEntity<ExceptionResponse> handleNotFound(ResourceNotFoundException e){
        ExceptionResponse exceptionResponse = new ExceptionResponse();

        exceptionResponse.setMessage(e.getMessage());
        exceptionResponse.setTimestamp(LocalDateTime.now());
        exceptionResponse.setStatus(HttpStatus.NOT_FOUND.value());

        return new ResponseEntity<>(exceptionResponse, HttpStatus.NOT_FOUND);

        // must wrap responses in a ResponseEntity to bypass default Spring MVC serialization
    }

    @ExceptionHandler
    public ResponseEntity<ExceptionResponse> handleIllegalOperation(IllegalOperationException e){
        ExceptionResponse exceptionResponse = new ExceptionResponse();

        exceptionResponse.setMessage(e.getMessage());
        exceptionResponse.setTimestamp(LocalDateTime.now());
        exceptionResponse.setStatus(HttpStatus.BAD_REQUEST.value());

        return new ResponseEntity<>(exceptionResponse, HttpStatus.BAD_REQUEST);

    }


}
