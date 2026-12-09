package com.example.employeemanagement.security;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.*;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.*;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
@Configuration @EnableWebSecurity
public class SecurityConfig {
    private final JwtAuthenticationFilter jwtFilter; private final UserDetailsService userDetailsService;
    public SecurityConfig(JwtAuthenticationFilter jwtFilter,UserDetailsService userDetailsService){
        this.jwtFilter=jwtFilter;this.userDetailsService=userDetailsService;
    }
    @Bean public PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder();}
    @Bean public AuthenticationProvider authenticationProvider(){
        DaoAuthenticationProvider provider=new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());return provider;
    }
    @Bean public AuthenticationManager authenticationManager(AuthenticationConfiguration config)throws Exception{return config.getAuthenticationManager();}
    @Bean public FilterRegistrationBean<JwtAuthenticationFilter> jwtFilterRegistration(JwtAuthenticationFilter filter){
        FilterRegistrationBean<JwtAuthenticationFilter> bean=new FilterRegistrationBean<>(filter);bean.setEnabled(false);return bean;
    }
    @Bean public SecurityFilterChain securityFilterChain(HttpSecurity http)throws Exception{
        http.csrf(csrf->csrf.disable()).formLogin(form->form.disable()).httpBasic(basic->basic.disable())
            .sessionManagement(session->session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authenticationProvider(authenticationProvider())
            .authorizeHttpRequests(auth->auth
                .requestMatchers("/api/auth/**","/error").permitAll()
                .requestMatchers(HttpMethod.GET,"/api/employees/**","/api/departments/**").authenticated()
                .requestMatchers("/api/employees/**").hasRole("ADMIN")
                .requestMatchers("/api/departments/**").authenticated()
                .anyRequest().authenticated())
            .exceptionHandling(ex->ex
                .authenticationEntryPoint((req,res,e)->res.sendError(401,"Unauthorized"))
                .accessDeniedHandler((req,res,e)->res.sendError(403,"Forbidden")))
            .addFilterBefore(jwtFilter,UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
