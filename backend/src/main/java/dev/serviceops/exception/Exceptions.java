package dev.serviceops.exception;

import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.Map;

@RestControllerAdvice
public class Exceptions {
    public static class ApiException extends RuntimeException {
        public final HttpStatus status;
        public ApiException(HttpStatus status,String message){super(message);this.status=status;}
    }
    @ExceptionHandler(ApiException.class)
    ResponseEntity<Map<String,Object>> handle(ApiException ex){
        return ResponseEntity.status(ex.status).body(Map.of("timestamp",Instant.now(),"status",ex.status.value(),"error",ex.getMessage()));
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<Map<String,Object>> invalid(MethodArgumentNotValidException ex){
        String message=ex.getBindingResult().getFieldErrors().stream()
                .map(e->e.getField()+": "+e.getDefaultMessage()).findFirst().orElse("Invalid request");
        return ResponseEntity.badRequest().body(Map.of("timestamp",Instant.now(),"status",400,"error",message));
    }
}
