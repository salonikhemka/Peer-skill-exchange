package com.peerskill.config;

import com.peerskill.security.JwtAuthFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * Spring Security configuration.
 *
 * Key decisions:
 * - STATELESS sessions: no HTTP session is created or used; every request must carry its own JWT
 * - /api/auth/** is public (register and login don't require a token)
 * - Every other endpoint requires a valid JWT (authenticated())
 * - CSRF disabled: not needed for REST APIs that don't use cookies for auth
 * - JwtAuthFilter runs BEFORE UsernamePasswordAuthenticationFilter (which handles form logins)
 * - CORS allows any localhost port and the Netlify frontend origin
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private JwtAuthFilter jwtAuthFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // Disable CSRF — safe for JWT-based REST APIs
            .csrf(csrf -> csrf.disable())

            // Configure CORS using our CorsConfigurationSource bean
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))

            // No server-side sessions — every request is stateless
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            // Access rules
            .authorizeHttpRequests(auth -> auth
                // Auth endpoints are public — anyone can register/login
                .requestMatchers("/api/auth/**").permitAll()
                // All other endpoints require a valid JWT
                .anyRequest().authenticated()
            )

            // Register our JWT filter to run before the default form-login filter
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * BCrypt password encoder with strength 12.
     * Used in AuthController to hash passwords on register and verify on login.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    /**
     * CORS configuration allowing the frontend (localhost dev + Netlify) to call the API.
     * For production, replace "*" origins with your actual Netlify URL.
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        // Allow any localhost port (for dev) and Netlify deployment
        configuration.setAllowedOriginPatterns(List.of("http://localhost:*", "http://127.0.0.1:*", "https://*.netlify.app", "null"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
