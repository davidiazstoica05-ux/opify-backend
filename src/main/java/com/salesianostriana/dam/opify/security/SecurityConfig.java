package com.salesianostriana.dam.opify.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Configuración de seguridad PROVISIONAL: de momento todo es público (permitAll)
 * para poder desarrollar el resto de funcionalidades sin login.
 *
 * Ojo: no basta con no tener esta clase. Con spring-boot-starter-security en el pom,
 * si no hay un SecurityFilterChain propio Spring protege TODO con un login básico.
 *
 * TODO (issue "Registro + login + JWT"), de punta a punta:
 *   1. Usuario implementa UserDetails (getAuthorities a partir del rol) y bean UserDetailsService.
 *   2. Servicio que genera y valida el JWT (librería jjwt, ya está en el pom).
 *   3. Filtro OncePerRequestFilter que lea "Authorization: Bearer <token>".
 *   4. Aquí: sesión STATELESS, rutas públicas (/auth/register, /auth/login) y por rol
 *      (/admin/** solo ADMIN...), y opciones 401/403 con Problem Details.
 *   5. Endpoints /auth/register, /auth/login, /auth/me y /auth/password (ver docs/API.md).
 *   6. En el front: AuthService, jwtInterceptor, authGuard y roleGuard.
 */
@Configuration
public class SecurityConfig {

    @Value("${opify.cors.allowed-origins}")
    private List<String> allowedOrigins;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
                // La consola H2 se pinta en un <iframe>: hay que permitirlo para nuestro propio origen.
                .headers(h -> h.frameOptions(fo -> fo.sameOrigin()));

        return http.build();
    }

    /**
     * BCrypt (con prefijo {bcrypt}). Ya lo usa DataSeed para guardar las contraseñas
     * cifradas desde el principio, y lo usará el registro.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    /** El front de Angular (localhost:4200) llama desde otro origen: hay que permitirlo. */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(allowedOrigins);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        config.setMaxAge(3600L);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
