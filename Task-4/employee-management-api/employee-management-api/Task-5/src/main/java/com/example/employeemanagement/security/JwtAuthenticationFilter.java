package com.example.employeemanagement.security;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtService jwtService; private final UserDetailsService userDetailsService;
    public JwtAuthenticationFilter(JwtService jwtService,UserDetailsService userDetailsService){
        this.jwtService=jwtService;this.userDetailsService=userDetailsService;
    }
    @Override protected void doFilterInternal(HttpServletRequest request,HttpServletResponse response,FilterChain chain)
            throws ServletException,IOException {
        String header=request.getHeader(HttpHeaders.AUTHORIZATION);
        if(header==null || !header.startsWith("Bearer ")){chain.doFilter(request,response);return;}
        try {
            String token=header.substring(7), username=jwtService.extractUsername(token);
            if(username==null){reject(response);return;}
            if(SecurityContextHolder.getContext().getAuthentication()==null){
                UserDetails user=userDetailsService.loadUserByUsername(username);
                if(!jwtService.isTokenValid(token,user)){reject(response);return;}
                UsernamePasswordAuthenticationToken auth=new UsernamePasswordAuthenticationToken(user,null,user.getAuthorities());
                auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(auth);
            }
        } catch(JwtException | IllegalArgumentException | UsernameNotFoundException ex){
            SecurityContextHolder.clearContext();reject(response);return;
        }
        chain.doFilter(request,response);
    }
    private void reject(HttpServletResponse response)throws IOException{
        response.setStatus(401);response.setContentType("application/json");
        response.getWriter().write("{\"status\":401,\"error\":\"Unauthorized\",\"message\":\"Invalid or expired JWT token\"}");
    }
}
