package com.finpilot.security;

import com.finpilot.auth.repository.UserSessionRepository;
import com.finpilot.user.repository.UserRepository;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.NoSuchElementException;
import java.time.Instant;
import java.util.UUID;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtService jwtService;
    private final UserSessionRepository sessions;
    private final UserRepository users;

    public JwtAuthenticationFilter(JwtService jwtService, UserSessionRepository sessions, UserRepository users) {
        this.jwtService = jwtService; this.sessions = sessions; this.users = users;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            try {
                Claims claims = jwtService.parse(header.substring(7));
                UUID sessionId = UUID.fromString(claims.get("sid", String.class));
                UUID userId = UUID.fromString(claims.get("uid", String.class));
                var session = sessions.findByIdAndRevokedAtIsNull(sessionId).orElseThrow();
                if (session.getExpiresAt().isBefore(Instant.now()) || !session.getUserId().equals(userId)) throw new IllegalArgumentException("Expired session");
                var user = users.findById(userId).orElseThrow();
                var auth = new UsernamePasswordAuthenticationToken(user.getEmail(), null, java.util.List.of(new SimpleGrantedAuthority("ROLE_USER")));
                SecurityContextHolder.getContext().setAuthentication(auth);
            } catch (io.jsonwebtoken.JwtException | IllegalArgumentException | NoSuchElementException exception) {
                SecurityContextHolder.clearContext();
            }
        }
        chain.doFilter(request, response);
    }
}
