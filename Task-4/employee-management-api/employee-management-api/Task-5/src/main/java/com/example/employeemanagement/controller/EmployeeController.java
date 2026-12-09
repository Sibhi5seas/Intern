package com.example.employeemanagement.controller;
import com.example.employeemanagement.dto.*;
import com.example.employeemanagement.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.data.domain.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/employees")
public class EmployeeController {
    private final EmployeeService service;
    public EmployeeController(EmployeeService service){this.service=service;}
    @PostMapping public ResponseEntity<EmployeeResponse> create(@Valid @RequestBody EmployeeRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createEmployee(request));
    }
    @GetMapping public ResponseEntity<Page<EmployeeResponse>> getAll(
        @RequestParam(required=false) String name,@RequestParam(required=false) Long departmentId,
        @RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="10") int size,
        @RequestParam(defaultValue="id") String sortBy,@RequestParam(defaultValue="asc") String direction){
        if(page<0||size<1||size>100)throw new IllegalArgumentException("Page must be 0 or greater and size must be between 1 and 100");
        if(!sortBy.matches("id|name|email|salary"))throw new IllegalArgumentException("sortBy must be one of: id, name, email, salary");
        Sort sort=direction.equalsIgnoreCase("desc")?Sort.by(sortBy).descending():Sort.by(sortBy).ascending();
        return ResponseEntity.ok(service.getEmployees(name,departmentId,PageRequest.of(page,size,sort)));
    }
    @GetMapping("/{id}") public ResponseEntity<EmployeeResponse> getOne(@PathVariable Long id){return ResponseEntity.ok(service.getEmployeeById(id));}
    @PutMapping("/{id}") public ResponseEntity<EmployeeResponse> update(@PathVariable Long id,@Valid @RequestBody EmployeeRequest request){
        return ResponseEntity.ok(service.updateEmployee(id,request));
    }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id){service.deleteEmployee(id);return ResponseEntity.noContent().build();}
}
