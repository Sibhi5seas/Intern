package com.example.employeemanagement.dto;
import java.math.BigDecimal;
public class EmployeeResponse {
    private final Long id, departmentId; private final String name,email,departmentName; private final BigDecimal salary;
    public EmployeeResponse(Long id,String name,String email,BigDecimal salary,Long departmentId,String departmentName){
        this.id=id;this.name=name;this.email=email;this.salary=salary;this.departmentId=departmentId;this.departmentName=departmentName;
    }
    public Long getId(){return id;} public String getName(){return name;} public String getEmail(){return email;}
    public BigDecimal getSalary(){return salary;} public Long getDepartmentId(){return departmentId;}
    public String getDepartmentName(){return departmentName;}
}
