package com.messmate;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

// Runs on every request: reads the token from the "Authorization: Bearer ..." header
// and, if it is valid, tells Spring Security who the user is.
// NOTE: this class is created inside SecurityConfig, so it must not have @Component on it.
public class JwtAuthFilter extends OncePerRequestFilter {

    private static final ZoneId IST = ZoneId.of("Asia/Kolkata");

    private final JwtService jwtService;
    private final UserRepository userRepository;

    public JwtAuthFilter(JwtService jwtService, UserRepository userRepository) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String header = request.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ")) {
            Claims claims = jwtService.parseClaims(header.substring(7));

            if (claims != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                userRepository.findByEmail(claims.getSubject())
                        .filter(User::isActive)
                        .filter(user -> issuedAfterPasswordChange(claims, user))
                        .ifPresent(user -> {
                            var authentication = new UsernamePasswordAuthenticationToken(
                                    user.getEmail(),
                                    null,
                                    List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))
                            );
                            SecurityContextHolder.getContext().setAuthentication(authentication);
                        });
            }
        }

        filterChain.doFilter(request, response);
    }

    // A token made before the last password change is no longer accepted
    private boolean issuedAfterPasswordChange(Claims claims, User user) {
        LocalDateTime changedAt = user.getPasswordChangedAt();
        if (changedAt == null || claims.getIssuedAt() == null) {
            return true;
        }
        Instant changed = changedAt.atZone(IST).toInstant().truncatedTo(ChronoUnit.SECONDS);
        return !claims.getIssuedAt().toInstant().isBefore(changed);
    }
}
