package com.salesianostriana.dam.opify.security;

import com.salesianostriana.dam.opify.model.Usuario;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

/**
 * Genera y valida los tokens JWT (librería jjwt).
 *
 * Un token tiene tres partes: header.payload.firma. El payload se puede leer
 * (es Base64, no está cifrado), pero no se puede modificar sin la clave: si alguien
 * cambia un claim, la firma deja de cuadrar y extraerUsername() lo rechaza.
 * Por eso solo guardamos el username y el rol, nunca datos sensibles.
 */
@Service
public class JwtService {

    private final SecretKey clave;
    private final Duration expiracion;

    /**
     * @param secreto    clave HMAC en Base64 (mínimo 256 bits para HS256). En prod viene de JWT_SECRET.
     * @param expiracion cuánto vive un token, p. ej. "8h" (Spring lo convierte a Duration).
     */
    public JwtService(@Value("${opify.jwt.secret}") String secreto,
                      @Value("${opify.jwt.expiracion}") Duration expiracion) {
        // hmacShaKeyFor lanza WeakKeyException si la clave es corta: mejor fallar al arrancar.
        this.clave = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secreto));
        this.expiracion = expiracion;
    }

    /** Crea un token firmado para el usuario: sub = username, rol, iat y exp. */
    public String generarToken(Usuario usuario) {
        Instant ahora = Instant.now();
        return Jwts.builder()
                .subject(usuario.getUsername())
                .claim("rol", usuario.getRol().name())
                .issuedAt(Date.from(ahora))
                .expiration(Date.from(ahora.plus(expiracion)))
                .signWith(clave) // elige HS256 a partir del tamaño de la clave
                .compact();
    }

    /**
     * Comprueba firma y caducidad y devuelve el username (claim "sub").
     *
     * @throws JwtException si el token está mal formado, manipulado o caducado
     */
    public String extraerUsername(String token) {
        return Jwts.parser()
                .verifyWith(clave)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }
}
