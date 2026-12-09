package com.example.employeemanagement.service;
import com.example.employeemanagement.dto.*;
import com.example.employeemanagement.entity.*;
import com.example.employeemanagement.repository.UserRepository;
import com.example.employeemanagement.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.*;
import org.springframework.security.core.*;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.Locale;
@Service
public class AuthService {
    private final UserRepository users; private final PasswordEncoder encoder;
    private final AuthenticationManager manager; private final JwtService jwt;
    public AuthService(UserRepository users,PasswordEncoder encoder,AuthenticationManager manager,JwtService jwt){
        this.users=users;this.encoder=encoder;this.manager=manager;this.jwt=jwt;
    }
    @Transactional public void register(RegisterRequest request){
        String username=request.getUsername().trim(), email=request.getEmail().trim().toLowerCase(Locale.ROOT);
        if(users.existsByUsername(username))throw new ResponseStatusException(HttpStatus.CONFLICT,"Username is already registered");
        if(users.existsByEmailIgnoreCase(email))throw new ResponseStatusException(HttpStatus.CONFLICT,"Email is already registered");
        users.save(new AppUser(username,email,encoder.encode(request.getPassword()),Role.USER));
    }
    public AuthResponse login(LoginRequest request){
        Authentication authentication;
        try{authentication=manager.authenticate(new UsernamePasswordAuthenticationToken(request.getUsername(),request.getPassword()));}
        catch(AuthenticationException ex){throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid username or password");}
        UserDetails details=(UserDetails)authentication.getPrincipal();
        AppUser user=users.findByUsername(details.getUsername())
                .orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid credentials"));
        return new AuthResponse(jwt.generateToken(details),jwt.getExpirationMs(),user.getUsername(),user.getRole().name());
    }
}
