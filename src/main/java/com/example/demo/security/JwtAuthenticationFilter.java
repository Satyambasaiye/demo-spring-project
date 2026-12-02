package com.example.demo.security;
 
import jakarta.servlet.FilterChain;

import jakarta.servlet.ServletException;

import jakarta.servlet.http.HttpServletRequest;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import org.springframework.security.core.authority.SimpleGrantedAuthority;

import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;

import org.springframework.stereotype.Component;

import org.springframework.web.filter.OncePerRequestFilter;
 
import java.io.IOException;

import java.util.Collections;

import java.util.List;
 
@Component

public class JwtAuthenticationFilter extends OncePerRequestFilter {
 
    private final JwtService jwtService;
 
    public JwtAuthenticationFilter(JwtService jwtService) {

        this.jwtService = jwtService;

    }
 
    @Override

    protected void doFilterInternal(HttpServletRequest request,

                                    HttpServletResponse response,

                                    FilterChain filterChain) throws ServletException, IOException {
 
        // 1. Check Authorization header first, then fall back to ?token= URL query parameter

        String jwt = null;

        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {

            jwt = authHeader.substring(7);

        } else if (request.getParameter("token") != null && !request.getParameter("token").isBlank()) {

            jwt = request.getParameter("token");

        }
 
        // 2. Validate token and populate SecurityContext

        if (jwt != null && SecurityContextHolder.getContext().getAuthentication() == null) {

            if (jwtService.isTokenValid(jwt)) {

                String username = jwtService.extractUsername(jwt);
 
                // Optional: If your JwtService has extractRole(jwt), include it as an authority

                List<SimpleGrantedAuthority> authorities = Collections.emptyList();

                // Example if your token has a "role" claim:

                // String role = jwtService.extractClaim(jwt, claims -> claims.get("role", String.class));

                // if (role != null) {

                //     authorities = List.of(new SimpleGrantedAuthority(role.startsWith("ROLE_") ? role : "ROLE_" + role));

                // }
 
                UsernamePasswordAuthenticationToken authToken =

                        new UsernamePasswordAuthenticationToken(username, null, authorities);
 
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                SecurityContextHolder.getContext().setAuthentication(authToken);

            }

        }
 
        // 3. Continue filter chain

        filterChain.doFilter(request, response);

    }

}

 