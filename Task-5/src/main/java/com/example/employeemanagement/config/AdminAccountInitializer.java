package com.example.employeemanagement.config;
import com.example.employeemanagement.entity.*;
import com.example.employeemanagement.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;
@Configuration
public class AdminAccountInitializer {
    @Value("${app.admin.username:}") private String username;
    @Value("${app.admin.email:}") private String email;
    @Value("${app.admin.password:}") private String password;
    @Bean CommandLineRunner createInitialAdmin(UserRepository repo,PasswordEncoder encoder){
        return args->{
            if(username.isBlank()&&email.isBlank()&&password.isBlank())return;
            if(username.isBlank()||email.isBlank()||password.isBlank())
                throw new IllegalStateException("Set ADMIN_USERNAME, ADMIN_EMAIL and ADMIN_PASSWORD together.");
            if(password.length()<12)throw new IllegalStateException("Initial ADMIN_PASSWORD must contain at least 12 characters.");
            if(repo.existsByUsername(username))return;
            if(repo.existsByEmailIgnoreCase(email))throw new IllegalStateException("The configured ADMIN_EMAIL is already used.");
            repo.save(new AppUser(username,email.toLowerCase(),encoder.encode(password),Role.ADMIN));
        };
    }
}
