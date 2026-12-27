
package com.horizonhr.auth_service.security;

import com.horizonhr.auth_service.service.JwtService;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtAuthFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain) throws ServletException, IOException {

        String header = request.getHeader("Authorization");

        // DEBUG 1: Check incoming request
        System.out.println("========== JWT DEBUG ==========");
        System.out.println("Requested URL: " + request.getRequestURI());
        System.out.println("Authorization header present: " + (header != null));

        if (header != null && header.startsWith("Bearer ")) {
            try {
                String token = header.substring(7);

                String email = jwtService.extractEmail(token);
                String role = jwtService.extractRole(token);

                // DEBUG 2: Check extracted JWT information
                System.out.println("JWT validation successful");
                System.out.println("JWT role: " + role);

                var authentication =
                        new UsernamePasswordAuthenticationToken(
                                email,
                                null,
                                List.of(new SimpleGrantedAuthority("ROLE_" + role))
                        );

                SecurityContextHolder.getContext()
                        .setAuthentication(authentication);

                // DEBUG 3: Check authentication
                System.out.println("Authentication set successfully");

            } catch (JwtException | IllegalArgumentException ex) {

                System.out.println("JWT validation failed: "
                        + ex.getClass().getSimpleName());

                SecurityContextHolder.clearContext();
            }
        } else {
            System.out.println("No valid Bearer token found");
        }

        System.out.println("===============================");

        chain.doFilter(request, response);
    }
}
