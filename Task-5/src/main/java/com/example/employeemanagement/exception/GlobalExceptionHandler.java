package com.example.employeemanagement.exception;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.*;
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ResourceNotFoundException.class) public ResponseEntity<Map<String,Object>> notFound(ResourceNotFoundException ex){return build(HttpStatus.NOT_FOUND,ex.getMessage());}
    @ExceptionHandler(DuplicateEmailException.class) public ResponseEntity<Map<String,Object>> duplicate(DuplicateEmailException ex){return build(HttpStatus.CONFLICT,ex.getMessage());}
    @ExceptionHandler(MethodArgumentNotValidException.class) public ResponseEntity<Map<String,Object>> validation(MethodArgumentNotValidException ex){
        Map<String,String> errors=new LinkedHashMap<>();ex.getBindingResult().getFieldErrors().forEach(e->errors.put(e.getField(),e.getDefaultMessage()));
        Map<String,Object> body=new LinkedHashMap<>();body.put("timestamp",LocalDateTime.now());body.put("status",400);body.put("error","Validation failed");body.put("details",errors);
        return ResponseEntity.badRequest().body(body);
    }
    @ExceptionHandler(HttpMessageNotReadableException.class) public ResponseEntity<Map<String,Object>> badJson(HttpMessageNotReadableException ex){return build(HttpStatus.BAD_REQUEST,"Request body is missing or contains invalid JSON/data types");}
    @ExceptionHandler(IllegalArgumentException.class) public ResponseEntity<Map<String,Object>> badArgument(IllegalArgumentException ex){return build(HttpStatus.BAD_REQUEST,ex.getMessage());}
    @ExceptionHandler(DataIntegrityViolationException.class) public ResponseEntity<Map<String,Object>> conflict(DataIntegrityViolationException ex){return build(HttpStatus.CONFLICT,"The request conflicts with an existing database record");}
    private ResponseEntity<Map<String,Object>> build(HttpStatus status,String message){
        Map<String,Object> body=new LinkedHashMap<>();body.put("timestamp",LocalDateTime.now());body.put("status",status.value());body.put("error",status.getReasonPhrase());body.put("message",message);
        return ResponseEntity.status(status).body(body);
    }
}
