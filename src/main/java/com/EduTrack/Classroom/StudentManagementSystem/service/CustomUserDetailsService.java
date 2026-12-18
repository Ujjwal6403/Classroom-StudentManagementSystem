package com.EduTrack.Classroom.StudentManagementSystem.service;

import com.EduTrack.Classroom.StudentManagementSystem.entity.UserEntity;
import com.EduTrack.Classroom.StudentManagementSystem.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomUserDetailsService implements UserDetailsService
{
    @Autowired
    private UserRepository userRepository;

    // Spring Security calls this method automatically during login
    // It passes the username from the login request
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException
    {
        // 1. Find user in MongoDB
        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        // 2. Convert role string → GrantedAuthority
        //    e.g. "ROLE_ADMIN" → SimpleGrantedAuthority("ROLE_ADMIN")
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority(user.getRole());

        // 3. Return Spring Security's UserDetails object
        //    Spring Security uses this to verify the password and check roles
        return new User(
                user.getUsername(),
                user.getPassword(),   // BCrypt hashed password from DB
                List.of(authority)    // list of roles/permissions
        );
    }
}
