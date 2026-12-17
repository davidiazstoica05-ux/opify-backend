package com.salesianostriana.dam.opify.security;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Lee la cabecera "Authorization: Bearer <token>" de cada petición y, si el token
 * es válido y el usuario sigue activo, lo deja autenticado en el SecurityContext.
 *
 * Si no hay token o no es válido NO corta la petición: sigue como anónima y es
 * SecurityConfig quien decide si la ruta lo permite o responde 401.
 *
 * Ojo: NO es un @Component. Si lo fuera, Spring Boot lo registraría además como filtro
 * del servlet y se ejecutaría fuera de la cadena de seguridad. Se crea en SecurityConfig.
 */
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String PREFIJO = "Bearer ";

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String cabecera = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (cabecera != null && cabecera.startsWith(PREFIJO)
                && SecurityContextHolder.getContext().getAuthentication() == null) {
            autenticar(cabecera.substring(PREFIJO.length()), request);
        }

        chain.doFilter(request, response);
    }

    private void autenticar(String token, HttpServletRequest request) {
        try {
            String username = jwtService.extraerUsername(token);
            // Cargamos el usuario de la BD en cada petición: si lo han desactivado o le han
            // cambiado el rol después de emitir el token, se nota al momento.
            UserDetails usuario = userDetailsService.loadUserByUsername(username);
            if (!usuario.isEnabled()) {
                return;
            }
            var autenticacion = new UsernamePasswordAuthenticationToken(
                    usuario, null, usuario.getAuthorities());
            autenticacion.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(autenticacion);
        } catch (JwtException | IllegalArgumentException | AuthenticationException e) {
            // Token manipulado, caducado o mal formado, o usuario borrado: seguimos como anónimos.
            SecurityContextHolder.clearContext();
        }
    }
}
