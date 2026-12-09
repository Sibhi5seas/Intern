package com.example.employeemanagement.dto;
public class AuthResponse {
    private final String token, tokenType, username, role;
    private final long expiresIn;
    public AuthResponse(String token,long expiresIn,String username,String role){
        this.token=token; this.tokenType="Bearer"; this.expiresIn=expiresIn; this.username=username; this.role=role;
    }
    public String getToken(){return token;} public String getTokenType(){return tokenType;}
    public long getExpiresIn(){return expiresIn;} public String getUsername(){return username;} public String getRole(){return role;}
}
