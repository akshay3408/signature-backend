package com.akshay.signatureapp.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.akshay.signatureapp.repository.UserRepository;
import com.akshay.signatureapp.model.User;

import java.io.IOException;
import java.util.Optional;
import java.util.Collections;

@Component
public class JwtFilter extends OncePerRequestFilter { 
    
    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserRepository userRepository;

    // @Override
    // protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
    //     String path = request.getRequestURI();
    //     // Skip JWT validation for public endpoints
    //     return path.startsWith("/auth/") || path.startsWith("/api/docs/");
    // } 

    @Override
protected boolean shouldNotFilter(HttpServletRequest request) {
    String path = request.getRequestURI();

    // Skip only auth endpoints
    return path.startsWith("/auth/");
}

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");

        String email = null;
        String token = null;

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            token = authHeader.substring(7);
            email = jwtService.extractEmail(token); 

            System.out.println("JWT Token received");
            System.out.println("Email from token: " + email);
        }

        if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {

            Optional<User> userOptional = userRepository.findByEmail(email);

            if (userOptional.isPresent() && jwtService.isTokenValid(token, email)) {

                User user = userOptional.get();
                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                                email,
                                null,
                                Collections.emptyList()
                        );

                authToken.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                );

                SecurityContextHolder.getContext().setAuthentication(authToken); 
            }
        }

        filterChain.doFilter(request, response);
    }
} 