package com.example.employeemanagement.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
public class EmployeeRequest {
    @NotBlank @Size(max=80) private String name;
    @NotBlank @Email @Size(max=120) private String email;
    @NotNull @DecimalMin("0.01") @Digits(integer=10,fraction=2) private BigDecimal salary;
    @NotNull @Positive private Long departmentId;
    public String getName(){return name;} public String getEmail(){return email;}
    public BigDecimal getSalary(){return salary;} public Long getDepartmentId(){return departmentId;}
    public void setName(String name){this.name=name;} public void setEmail(String email){this.email=email;}
    public void setSalary(BigDecimal salary){this.salary=salary;} public void setDepartmentId(Long departmentId){this.departmentId=departmentId;}
}
