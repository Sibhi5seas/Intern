package com.example.employeemanagement.controller;
import com.example.employeemanagement.dto.DepartmentResponse;
import com.example.employeemanagement.service.DepartmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/departments")
public class DepartmentController {
    private final DepartmentService service;
    public DepartmentController(DepartmentService service){this.service=service;}
    @GetMapping public ResponseEntity<List<DepartmentResponse>> getAllDepartments(){return ResponseEntity.ok(service.getAllDepartments());}
}
