package com.MyPath.S_B.Exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.List;

@ControllerAdvice
public class ResponseException {
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<?> NoResourceFoundException(NoResourceFoundException e) {
        List<ErrorItem> Li_Er = List.of(new ErrorItem("Custom Error: Resource not found"));
        return new ResponseEntity<>(new FormatResponse<>(Li_Er), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(throwException.class)
    public ResponseEntity<?> GlobalException(throwException e) {
        List<ErrorItem> Li_Er = List.of(new ErrorItem(e.getMessage()));
        return new ResponseEntity<>(new FormatResponse<>(Li_Er), HttpStatus.resolve(e.getCode()));
    }
}
