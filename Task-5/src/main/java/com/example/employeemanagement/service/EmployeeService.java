package com.example.employeemanagement.service;
import com.example.employeemanagement.dto.*;
import com.example.employeemanagement.entity.*;
import com.example.employeemanagement.exception.*;
import com.example.employeemanagement.repository.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Locale;
@Service @Transactional
public class EmployeeService {
    private final EmployeeRepository employees; private final DepartmentRepository departments;
    public EmployeeService(EmployeeRepository employees,DepartmentRepository departments){this.employees=employees;this.departments=departments;}
    public EmployeeResponse createEmployee(EmployeeRequest r){
        String email=normalize(r.getEmail());if(employees.existsByEmailIgnoreCase(email))throw new DuplicateEmailException("An employee with this email already exists");
        Employee e=new Employee();e.setName(r.getName().trim());e.setEmail(email);e.setSalary(r.getSalary());e.setDepartment(findDepartment(r.getDepartmentId()));
        return toResponse(employees.save(e));
    }
    @Transactional(readOnly=true) public Page<EmployeeResponse> getEmployees(String name,Long departmentId,Pageable pageable){
        boolean hasName=name!=null&&!name.isBlank(), hasDepartment=departmentId!=null; Page<Employee> result;
        if(hasName&&hasDepartment)result=employees.findByNameContainingIgnoreCaseAndDepartment_Id(name.trim(),departmentId,pageable);
        else if(hasName)result=employees.findByNameContainingIgnoreCase(name.trim(),pageable);
        else if(hasDepartment)result=employees.findByDepartment_Id(departmentId,pageable);
        else result=employees.findAll(pageable);
        return result.map(this::toResponse);
    }
    @Transactional(readOnly=true) public EmployeeResponse getEmployeeById(Long id){return toResponse(findEmployee(id));}
    public EmployeeResponse updateEmployee(Long id,EmployeeRequest r){
        Employee e=findEmployee(id);String email=normalize(r.getEmail());
        if(employees.existsByEmailIgnoreCaseAndIdNot(email,id))throw new DuplicateEmailException("Another employee is already registered with this email");
        e.setName(r.getName().trim());e.setEmail(email);e.setSalary(r.getSalary());e.setDepartment(findDepartment(r.getDepartmentId()));
        return toResponse(employees.save(e));
    }
    public void deleteEmployee(Long id){employees.delete(findEmployee(id));}
    private Employee findEmployee(Long id){return employees.findById(id).orElseThrow(()->new ResourceNotFoundException("Employee not found with id: "+id));}
    private Department findDepartment(Long id){return departments.findById(id).orElseThrow(()->new ResourceNotFoundException("Department not found with id: "+id));}
    private String normalize(String email){return email.trim().toLowerCase(Locale.ROOT);}
    private EmployeeResponse toResponse(Employee e){Department d=e.getDepartment();return new EmployeeResponse(e.getId(),e.getName(),e.getEmail(),e.getSalary(),d.getId(),d.getName());}
}
