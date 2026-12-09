package com.example.employeemanagement.service;
import com.example.employeemanagement.dto.DepartmentResponse;
import com.example.employeemanagement.repository.DepartmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
@Service
public class DepartmentService {
    private final DepartmentRepository repo;
    public DepartmentService(DepartmentRepository repo){this.repo=repo;}
    @Transactional(readOnly=true) public List<DepartmentResponse> getAllDepartments(){
        return repo.findAll().stream().map(d->new DepartmentResponse(d.getId(),d.getName())).toList();
    }
}
