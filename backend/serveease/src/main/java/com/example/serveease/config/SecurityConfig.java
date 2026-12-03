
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

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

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
            .cors(cors -> {})

            .csrf(AbstractHttpConfigurer::disable)

            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            .authorizeHttpRequests(auth -> auth

                .requestMatchers("/api/health/**").permitAll()
                .requestMatchers("/error").permitAll()

                // Authentication
                .requestMatchers("/api/auth/register").permitAll()
                .requestMatchers("/api/auth/login").permitAll()

                // Admin
                .requestMatchers("/api/admin/**").hasRole("ADMIN")

                // Public category viewing
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/categories/**"
                ).permitAll()

                // Public provider viewing
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/providers"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/providers/*/slots"
                ).permitAll()

                // Provider availability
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

                // Provider profile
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

                // Bookings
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

                // RAG document management
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/rag/documents"
                ).hasAnyRole("PROVIDER", "ADMIN")

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/rag/documents"
                ).hasAnyRole("PROVIDER", "ADMIN")

                .requestMatchers(
                    HttpMethod.DELETE,
                    "/api/rag/documents/*"
                ).hasAnyRole("PROVIDER", "ADMIN")

                // RAG chat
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
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(
            List.of("http://localhost:5173")
        );

        configuration.setAllowedMethods(
            List.of("GET", "POST", "PUT", "DELETE", "OPTIONS")
        );

        configuration.setAllowedHeaders(
            List.of("Authorization", "Content-Type")
        );

        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
            new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
