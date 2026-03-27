package com.peerskill.security;

import com.peerskill.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

/**
 * JWT Authentication Filter — runs ONCE per incoming HTTP request.
 *
 * HOW IT WORKS (for study):
 * 1. Extract the token from the Authorization header: "Bearer <token>"
 * 2. Validate the token using JwtUtils
 * 3. Extract the userId from the token
 * 4. Load the user from the database to confirm they exist
 * 5. Create an Authentication object and put it in the SecurityContext
 *
 * After step 5, Spring Security knows the request is authenticated.
 * Every controller can then call SecurityContextHolder.getContext().getAuthentication()
 * to get the current user — that's how @AuthenticationPrincipal works.
 *
 * If any step fails (no token, expired, tampered), the filter does nothing
 * and Spring Security rejects the request with 401 Unauthorized.
 */
@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private UserRepository userRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        // Step 1: Parse "Authorization: Bearer <token>"
        String token = parseJwt(request);

        // Step 2 & 3: Validate and extract userId
        if (token != null && jwtUtils.validateToken(token)) {
            Long userId = jwtUtils.getUserIdFromToken(token);

            // Step 4: Confirm user still exists in DB
            userRepository.findById(userId).ifPresent(user -> {
                // Step 5: Set authentication in SecurityContext
                // principal = userId (Long) so controllers can easily retrieve it
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                userId,                     // principal — can be retrieved in controllers
                                null,                       // credentials — not needed after token validation
                                Collections.emptyList()     // authorities — no roles in this app
                        );
                SecurityContextHolder.getContext().setAuthentication(authentication);
            });
        }

        // Always continue the filter chain — security rules in SecurityConfig handle rejection
        filterChain.doFilter(request, response);
    }

    /** Extract the raw token string from the Authorization header */
    private String parseJwt(HttpServletRequest request) {
        String headerAuth = request.getHeader("Authorization");
        if (StringUtils.hasText(headerAuth) && headerAuth.startsWith("Bearer ")) {
            return headerAuth.substring(7); // Remove "Bearer " prefix
        }
        return null;
    }
}
