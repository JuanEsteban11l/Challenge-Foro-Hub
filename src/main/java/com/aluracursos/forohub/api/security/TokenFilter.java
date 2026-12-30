package com.aluracursos.forohub.api.security;

import com.aluracursos.forohub.api.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

// Se ejecuta en cada petición: si trae un token válido, identifica al usuario.
// Si no lo trae, deja seguir y es SecurityConfig quien decide si esa ruta exige sesión.
public class TokenFilter extends OncePerRequestFilter {

    private static final String PREFIJO = "Bearer ";

    private final TokenService tokenService;
    private final UserRepository userRepository;

    public TokenFilter(TokenService tokenService, UserRepository userRepository) {
        this.tokenService = tokenService;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String cabecera = request.getHeader("Authorization");
        if (cabecera != null && cabecera.startsWith(PREFIJO)) {
            tokenService.leerLogin(cabecera.substring(PREFIJO.length()))
                    .flatMap(userRepository::findByLogin)
                    .ifPresent(usuario -> SecurityContextHolder.getContext().setAuthentication(
                            new UsernamePasswordAuthenticationToken(usuario, null, usuario.getAuthorities())));
        }
        chain.doFilter(request, response);
    }
}
