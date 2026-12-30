// security/JwtAuthenticationFilter.java
package com.poly.scolariteservice.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.List;

@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain)
            throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");

        // Pas de Bearer : on laisse passer, AuthorizationFilter refusera si la route est protégée
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        final String jwt = authHeader.substring(7);
        try {
            // Vérifie signature + expiration et lit le contenu
            Claims claims = jwtService.extractAllClaims(jwt);

            @SuppressWarnings("unchecked")
            List<String> roles = claims.get("roles", List.class);
            List<GrantedAuthority> authorities = (roles == null ? List.<String>of() : roles).stream()
                    .<GrantedAuthority>map(SimpleGrantedAuthority::new)
                    .toList();

            // etudiantId : absent pour un ADMIN. Number car JSON donne un Integer ou un Long
            Number n = claims.get("etudiantId", Number.class);
            Long etudiantId = (n == null) ? null : n.longValue();

            JwtUser principal = new JwtUser(claims.getSubject(), etudiantId);
            UsernamePasswordAuthenticationToken authToken =
                    new UsernamePasswordAuthenticationToken(principal, null, authorities);
            authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

            SecurityContextHolder.getContext().setAuthentication(authToken);
        } catch (JwtException | IllegalArgumentException e) {
            // Jeton altéré, expiré, mal formé ou vide : rejet immédiat
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Jeton JWT invalide ou expiré");
            return;
        }
        filterChain.doFilter(request, response);
    }
}