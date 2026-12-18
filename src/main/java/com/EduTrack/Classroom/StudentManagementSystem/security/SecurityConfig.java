package com.EduTrack.Classroom.StudentManagementSystem.security;

import com.EduTrack.Classroom.StudentManagementSystem.service.CustomUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity   // enables @PreAuthorize on controller methods
public class SecurityConfig
{
    @Autowired
    private JwtAuthFilter jwtAuthFilter;

    @Autowired
    private CustomUserDetailsService userDetailsService;

    // ------------------------------------------------------------------
    // 1. THE MAIN SECURITY RULES
    //    Defines which routes are public and which need a valid JWT
    // ------------------------------------------------------------------
    @Bean
    @Order(1)
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception
    {
        http
            // Disable CSRF — not needed for stateless REST APIs
            .csrf(csrf -> csrf.disable())

            // Disable default form login page — we use JWT, not browser forms
            .formLogin(form -> form.disable())

            // Disable HTTP Basic popup — we use JWT Bearer tokens
            .httpBasic(basic -> basic.disable())

            // Stateless session — Spring Security won't create HTTP sessions
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            // Route-level access rules
            .authorizeHttpRequests(auth -> auth

                // PUBLIC routes — no token needed
                .requestMatchers("/auth/**").permitAll()              // login & register
                .requestMatchers(
                    "/swagger-ui/**",
                    "/swagger-ui.html",
                    "/v3/api-docs/**",
                    "/api-docs/**"
                ).permitAll()                                         // Swagger UI

                // PROTECTED routes — valid JWT required for everything else
                .anyRequest().authenticated()
            )

            // Tell Spring Security to use our UserDetailsService + BCrypt
            .authenticationProvider(authenticationProvider())

            // Register JwtAuthFilter BEFORE Spring's built-in login filter
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // ------------------------------------------------------------------
    // 2. PASSWORD ENCODER
    //    BCrypt automatically salts and hashes passwords
    //    Used when registering (encoding) and logging in (matching)
    // ------------------------------------------------------------------
    @Bean
    public PasswordEncoder passwordEncoder()
    {
        return new BCryptPasswordEncoder();
    }

    // ------------------------------------------------------------------
    // 3. AUTHENTICATION PROVIDER
    //    Connects Spring Security to your CustomUserDetailsService
    //    and tells it to use BCrypt for password verification
    // ------------------------------------------------------------------
    @Bean
    public DaoAuthenticationProvider authenticationProvider()
    {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);  // where to find users
        provider.setPasswordEncoder(passwordEncoder());      // how to verify passwords
        return provider;
    }

    // ------------------------------------------------------------------
    // 4. AUTHENTICATION MANAGER
    //    Used in AuthController to trigger the login authentication flow
    //    Spring Boot auto-configures this from AuthenticationConfiguration
    // ------------------------------------------------------------------
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config)
            throws Exception
    {
        return config.getAuthenticationManager();
    }
}
