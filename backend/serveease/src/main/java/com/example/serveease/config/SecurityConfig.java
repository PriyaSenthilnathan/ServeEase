
package com.example.serveease.config;

import com.example.serveease.filter.JwtAuthenticationFilter;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.HttpMethod;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter) {

        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .csrf(AbstractHttpConfigurer::disable)

            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            .authorizeHttpRequests(auth -> auth

                .requestMatchers("/api/health/**").permitAll()


                .requestMatchers("/error").permitAll()

                .requestMatchers("/api/auth/register").permitAll()
                .requestMatchers("/api/auth/login").permitAll()

                .requestMatchers("/api/categories/**").permitAll()

                .requestMatchers(
                        HttpMethod.GET,
                        "/api/providers"
                ).permitAll()

                .requestMatchers(
                        HttpMethod.GET,
                        "/api/providers/*/slots"
                ).permitAll()

                .requestMatchers(
                        HttpMethod.GET,
                        "/api/providers/availability/me"
                ).hasRole("PROVIDER")

                .requestMatchers(
                        HttpMethod.PUT,
                        "/api/providers/availability"
                ).hasRole("PROVIDER")

                .requestMatchers(
                        HttpMethod.DELETE,
                        "/api/providers/availability/*"
                ).hasRole("PROVIDER")

                .requestMatchers(
                        HttpMethod.GET,
                        "/api/providers/me"
                ).hasRole("PROVIDER")

                .requestMatchers(
                        HttpMethod.POST,
                        "/api/providers/profile"
                ).hasRole("PROVIDER")

                .requestMatchers(
                        HttpMethod.PUT,
                        "/api/providers/profile"
                ).hasRole("PROVIDER")

                .requestMatchers(
                        HttpMethod.POST,
                        "/api/bookings"
                ).hasRole("USER")

                .requestMatchers(
                        HttpMethod.GET,
                        "/api/bookings/my"
                ).hasRole("USER")

                .requestMatchers(
                        HttpMethod.GET,
                        "/api/bookings/provider"
                ).hasRole("PROVIDER")

                .requestMatchers(
                        HttpMethod.PUT,
                        "/api/bookings/*/cancel"
                ).hasAnyRole("USER", "PROVIDER")

                .requestMatchers(
                HttpMethod.POST,
                "/api/rag/documents"
                ).hasRole("PROVIDER")

                .requestMatchers(
                        HttpMethod.GET,
                        "/api/rag/documents"
                ).hasRole("PROVIDER")

                .requestMatchers(
                        HttpMethod.DELETE,
                        "/api/rag/documents/*"
                ).hasRole("PROVIDER")

                .requestMatchers(
                        HttpMethod.POST,
                        "/api/rag/chat"
                ).hasRole("USER")

                .anyRequest().authenticated()
            )

            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
