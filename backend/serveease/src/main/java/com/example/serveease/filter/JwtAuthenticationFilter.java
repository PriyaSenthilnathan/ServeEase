
package com.example.serveease.filter;

import com.example.serveease.service.JwtService;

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
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String header = request.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ")) {

            String token = header.substring(7);

            if (jwtService.isTokenValid(token)) {

                String email = jwtService.extractEmail(token);
                String role = jwtService.extractRole(token);

                if (role != null &&
                        List.of("USER", "PROVIDER", "ADMIN").contains(role)) {

                    var authentication =
                            new UsernamePasswordAuthenticationToken(
                                    email,
                                    null,
                                    List.of(new SimpleGrantedAuthority("ROLE_" + role))
                            );

                    SecurityContextHolder.getContext()
                            .setAuthentication(authentication);
                }
            }
        }
        System.out.println("===== JWT DEBUG =====");
        System.out.println("Request: " + request.getRequestURI());

        var auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth != null) {
            System.out.println("Authenticated: " + auth.isAuthenticated());
            System.out.println("Authorities: " + auth.getAuthorities());
            System.out.println("Principal: " + auth.getName());
        } else {
            System.out.println("Authentication is NULL");
        }

        System.out.println("=====================");

        filterChain.doFilter(request, response);
    }
}
