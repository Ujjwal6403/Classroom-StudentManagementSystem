package com.EduTrack.Classroom.StudentManagementSystem.controller;

import com.EduTrack.Classroom.StudentManagementSystem.DTO.AuthRequestDTO;
import com.EduTrack.Classroom.StudentManagementSystem.entity.UserEntity;
import com.EduTrack.Classroom.StudentManagementSystem.repository.UserRepository;
import com.EduTrack.Classroom.StudentManagementSystem.response.ApiResponse;
import com.EduTrack.Classroom.StudentManagementSystem.security.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@Tag(name = "Authentication", description = "Register and login to get a JWT token")
public class AuthController
{
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;

    // ------------------------------------------------------------------
    // REGISTER — create a new user account
    // POST /auth/register
    // Body: { "username": "ujwal", "password": "secret123" }
    // ------------------------------------------------------------------
    @PostMapping("/register")
    @Operation(summary = "Register a new user")
    public ResponseEntity<ApiResponse<String>> register(@Valid @RequestBody AuthRequestDTO request)
    {
        // Check if username is already taken
        if (userRepository.existsByUsername(request.getUsername()))
        {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.failure("Username '" + request.getUsername() + "' is already taken", null));
        }

        // Build and save the new user
        UserEntity user = new UserEntity();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword())); // BCrypt hash
        user.setRole("ROLE_USER");  // default role for new registrations

        userRepository.save(user);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("User registered successfully", null));
    }

    // ------------------------------------------------------------------
    // LOGIN — verify credentials and return a JWT token
    // POST /auth/login
    // Body: { "username": "ujwal", "password": "secret123" }
    // Response: { "data": "eyJhbGci..." }  ← the JWT token
    // ------------------------------------------------------------------
    @PostMapping("/login")
    @Operation(summary = "Login and receive a JWT token")
    public ResponseEntity<ApiResponse<String>> login(@Valid @RequestBody AuthRequestDTO request)
    {
        try
        {
            // This triggers CustomUserDetailsService.loadUserByUsername()
            // then compares the provided password with the BCrypt hash in DB
            // Throws BadCredentialsException if wrong, nothing if correct
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername(),
                            request.getPassword()
                    )
            );
        }
        catch (BadCredentialsException e)
        {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.failure("Invalid username or password", null));
        }

        // Credentials are valid — generate and return the JWT token
        String token = jwtUtil.generateToken(request.getUsername());

        return ResponseEntity.ok(ApiResponse.success("Login successful", token));
    }

    // ------------------------------------------------------------------
    // REGISTER ADMIN — only an existing ADMIN can create another admin
    // POST /auth/register-admin
    // Requires: Authorization: Bearer <admin-token>
    // ------------------------------------------------------------------
    @PostMapping("/register-admin")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Register a new admin user (ADMIN only)")
    public ResponseEntity<ApiResponse<String>> registerAdmin(@Valid @RequestBody AuthRequestDTO request)
    {
        if (userRepository.existsByUsername(request.getUsername()))
        {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.failure("Username '" + request.getUsername() + "' is already taken", null));
        }

        UserEntity user = new UserEntity();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole("ROLE_ADMIN");  // admin role

        userRepository.save(user);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Admin registered successfully", null));
    }
}
