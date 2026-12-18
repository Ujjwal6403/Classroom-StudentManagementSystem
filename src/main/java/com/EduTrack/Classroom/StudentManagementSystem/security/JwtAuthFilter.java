package com.EduTrack.Classroom.StudentManagementSystem.security;

import com.EduTrack.Classroom.StudentManagementSystem.service.CustomUserDetailsService;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.security.SignatureException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthFilter extends OncePerRequestFilter
// OncePerRequestFilter guarantees this runs exactly once per request
{
    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException
    {
         // ------------------------------------------------------------------
        // 1. Read the Authorization header
        //    Expected format: "Bearer eyJhbGciOiJIUzI1NiJ9...."
        // ------------------------------------------------------------------
        String authHeader = request.getHeader("Authorization");

        // If there's no header or it doesn't start with "Bearer ", skip this filter
        // The request will go on to SecurityConfig which will block it if auth is required
        if (authHeader == null || !authHeader.startsWith("Bearer "))
        {
            filterChain.doFilter(request, response);
            return;
        }

        // ------------------------------------------------------------------
        // 2. Extract the token (strip "Bearer " prefix — 7 characters)
        // ------------------------------------------------------------------
        String token = authHeader.substring(7);
        String username = null;

        try
        {
            username = jwtUtil.extractUsername(token);
        }
        catch (ExpiredJwtException e)
        {
            // Token exists but has passed its expiry time
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token has expired");
            return;
        }
        catch (MalformedJwtException | SignatureException e)
        {
            // Token is tampered with or badly formed
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid token");
            return;
        }

        // ------------------------------------------------------------------
        // 3. If we got a username AND the SecurityContext is empty
        //    (meaning this request hasn't been authenticated yet)
        // ------------------------------------------------------------------
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null)
        {
            // Load full user details from MongoDB via CustomUserDetailsService
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);

            // Validate the token against the loaded user
            if (jwtUtil.isTokenValid(token, userDetails))
            {
                // ----------------------------------------------------------
                // 4. Create an authentication object and put it in the
                //    SecurityContext — this is how Spring Security knows
                //    the user is authenticated for this request
                // ----------------------------------------------------------
                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,              // principal (who is logged in)
                                null,                     // credentials (not needed after auth)
                                userDetails.getAuthorities() // roles e.g. [ROLE_ADMIN]
                        );

                // Attach extra request details (IP address, session ID, etc.)
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                // Set the authentication in the SecurityContext
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        // ------------------------------------------------------------------
        // 5. Continue to the next filter / controller
        // ------------------------------------------------------------------
        filterChain.doFilter(request, response);
    }
}
