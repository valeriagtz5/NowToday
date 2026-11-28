package com.example.NowToday.service;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

/**
 * Clase encargada de la generación y validación de los tokens de autenticación
 * en el sistema.
 * Lo hace por medio de una cadena codificada en Base64 con 3 partes separadas 
 * por puntos:
 *      eyJhbGciOiJIUzI1NiJ9         ← HEADER  (algoritmo de firma)
 *      .eyJzdWIiOiJjYXJsb3NfZGV2  ← PAYLOAD (datos: sub, iat, exp)
 *      .HMAC_FIRMA                   ← SIGNATURE (garantiza integridad)
 *
 * El PAYLOAD contiene los "claims" (afirmaciones):
 *   "sub"  → subject: quién es el usuario (guardamos el username)
 *   "iat"  → issued at: cuándo se generó
 *   "exp"  → expiration: cuándo expira
 *
 * La FIRMA evita que alguien modifique el token: si alguien cambia
 * cualquier carácter del payload, la firma deja de ser válida.
 */
@Service 
public class JwtService {

    /**
     * En aplication.properties está el jwt.secret, el programa lo recupera de
     * dicho archivo y lo inyecta, esto con el propósito de no poner directamente
     * el valor aquí en la implementación de la clase. 
     */
    @Value ("${jwt.secret}")
    private String secret;

    /**
     * También lo obtiene del archivo de aplication.properties; dura 24 horas. 
     */
    @Value("${jwt.expiration}")
    private long expiration;

    /**
     * crea la clave de firma.
     *
     * @return la clave de firma lista para usar
     */
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    /**
     * Genera el token.
     *
     * @param username el nombre de usuario que irá como "subject" del token
     * @return el JWT como String listo para enviarse al cliente
     */
    public String generateToken(String username) {
        return Jwts.builder()
                .subject(username) // sub = username
                .issuedAt(new Date()) // iat = ahora
                .expiration(new Date(System.currentTimeMillis() + expiration)) // exp = ahora + 24h
                .signWith(getSigningKey()) // firma con HS256
                .compact(); // genera el String final
    }

    /**
     * Extrae el "subject" (username) del JWT para determinar a qué usuario
     * pertenec. 
     * 
     * @param token el JWT como String
     * @return el username guardado en el "sub" del token
     */
    public String extractUsername(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(getSigningKey()) // indica la clave para verificar la firma
                .build()
                .parseSignedClaims(token) // parsea y valida el token
                .getPayload(); // obtiene el body (claims)

        return claims.getSubject(); // retorna el "sub" (username)
    }

    /**
     * Verifica si el token JWT es válido.
     *
     * @param token el JWT a validar
     * @return true si el token es válido, false en cualquier otro caso
     */
    public boolean isTokenValid(String token) {
        try {
            Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token); // si esto no lanza excepción, el token es válido
            return true;
        } catch (Exception e) {
            // Cualquier excepción (vencido, firma inválida, malformado) → false
            return false;
        }
    }

}
