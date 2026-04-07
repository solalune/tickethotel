package com.tickethotel.security;

import com.tickethotel.model.Role;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.List;

/**
 * Filtre exécuté à chaque requête HTTP.
 * Si un token JWT valide est présent dans le header Authorization,
 * on identifie l'utilisateur et on le met dans le contexte de sécurité.
 */
@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain chain) throws IOException, jakarta.servlet.ServletException {

        String header = request.getHeader("Authorization");

        // Token absent ou format incorrect → on passe sans authentifier
        if (header == null || !header.startsWith("Bearer ")) {
            chain.doFilter(request, response);
            return;
        }

        String token = header.substring(7); // Enlève "Bearer "

        if (jwtUtil.isValid(token)) {
            Long userId  = jwtUtil.getUserId(token);
            String email = jwtUtil.getEmail(token);
            String role  = jwtUtil.getRole(token);
            Long hotelId = jwtUtil.getHotelId(token);

            UserPrincipal principal = new UserPrincipal(userId, email, Role.valueOf(role), hotelId);

            UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                    principal, null,
                    List.of(new SimpleGrantedAuthority("ROLE_" + role))
            );

            SecurityContextHolder.getContext().setAuthentication(auth);
        }

        chain.doFilter(request, response);
    }
}
