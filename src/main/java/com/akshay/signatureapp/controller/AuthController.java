package com.akshay.signatureapp.controller;

import com.akshay.signatureapp.dto.RefreshTokenRequest;
import com.akshay.signatureapp.dto.RefreshTokenResponse;
import com.akshay.signatureapp.model.LoginRequest;
import com.akshay.signatureapp.model.RefreshToken;
import com.akshay.signatureapp.model.User;
import com.akshay.signatureapp.repository.UserRepository;
import com.akshay.signatureapp.security.JwtService;
import com.akshay.signatureapp.service.RefreshTokenService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "*", allowedHeaders = "*", methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE, RequestMethod.OPTIONS})
public class AuthController { 
    
    @Autowired
    private UserRepository userRepository; 

    @Autowired
    private RefreshTokenService refreshTokenService;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private PasswordEncoder passwordEncoder; 

    // ✅ REGISTER API
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {

        // check if user already exists
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().body("User already exists");
        }

        // encrypt password
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // save user
        userRepository.save(user);

        return ResponseEntity.ok("User registered successfully");
    }

    // ✅ LOGIN API (UPDATED WITH REFRESH TOKEN)
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {

        Optional<User> userOptional =
                userRepository.findByEmail(request.getEmail());

        if (userOptional.isEmpty()) {
            return ResponseEntity.status(404)
                    .body("User not found");
        }

        User user = userOptional.get();

        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPassword()
        )) {
            return ResponseEntity.status(401)
                    .body("Invalid password");
        }

        // generate access token
        String accessToken =
                jwtService.generateToken(user.getEmail());

        // generate refresh token
        RefreshToken refreshToken =
                refreshTokenService.createRefreshToken(user.getEmail());

        // return both tokens
        return ResponseEntity.ok(
                new RefreshTokenResponse(
                        accessToken,
                        refreshToken.getToken()
                )
        );
    }


    // ✅ REFRESH TOKEN API (NEW)
    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(
            @RequestBody RefreshTokenRequest request
    ) {

        RefreshToken refreshToken =
                refreshTokenService.findByToken(
                        request.getRefreshToken()
                );

        refreshTokenService.verifyExpiration(refreshToken);

        String newAccessToken =
                jwtService.generateToken(
                        refreshToken.getUser().getEmail()
                );

        return ResponseEntity.ok(
                new RefreshTokenResponse(
                        newAccessToken,
                        refreshToken.getToken()
                )
        );
    }
} 