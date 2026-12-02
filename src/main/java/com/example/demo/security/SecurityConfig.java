package com.example.demo.security;
 
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

import jakarta.servlet.DispatcherType;
 
@Configuration
@EnableWebSecurity
public class SecurityConfig {
 
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        System.out.println("Configuring security filter chain");
        http
            // 1. Prevent the browser's built-in Basic Auth popup
            .httpBasic(basic -> basic.disable())
            .formLogin(form -> form.disable())
 
            // 2. Allow the cross-laptop POST from Laptop 1 after login
            .csrf(csrf -> csrf.disable())

            // 3. Let EmiController handle auth checks and redirect to Laptop 1
            .authorizeHttpRequests(auth -> auth 
                .dispatcherTypeMatchers(DispatcherType.FORWARD, DispatcherType.ERROR).permitAll() 
                  .requestMatchers(org.springframework.http.HttpMethod.OPTIONS, "/**").permitAll()
                .requestMatchers("/products/*/emi-options", "/products/**","/css/**", "/js/**","/products/*/emi-page","/error").permitAll()
                .anyRequest().authenticated()
            );
            
        return http.build();
    }
}