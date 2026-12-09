package com.example.employeemanagement.controller;
import com.example.employeemanagement.dto.*;
import com.example.employeemanagement.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController @RequestMapping("/api/auth")
public class AuthController {
    private final AuthService service;
    public AuthController(AuthService service){this.service=service;}
    @PostMapping("/register") public ResponseEntity<Map<String,String>> register(@Valid @RequestBody RegisterRequest request){
        service.register(request);return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message","User registered successfully. You can now log in."));
    }
    @PostMapping("/login") public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request){
        return ResponseEntity.ok(service.login(request));
    }
}
