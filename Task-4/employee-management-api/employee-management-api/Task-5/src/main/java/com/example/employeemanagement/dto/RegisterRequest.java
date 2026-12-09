package com.example.employeemanagement.dto;
import jakarta.validation.constraints.*;
public class RegisterRequest {
    @NotBlank(message="Username is required") @Size(min=3,max=50) private String username;
    @NotBlank(message="Email is required") @Email @Size(max=120) private String email;
    @NotBlank(message="Password is required") @Size(min=8,max=72) private String password;
    public String getUsername(){return username;} public String getEmail(){return email;} public String getPassword(){return password;}
    public void setUsername(String username){this.username=username;} public void setEmail(String email){this.email=email;}
    public void setPassword(String password){this.password=password;}
}
