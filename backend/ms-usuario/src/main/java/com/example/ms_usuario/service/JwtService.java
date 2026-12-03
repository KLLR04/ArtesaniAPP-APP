package com.example.ms_usuario.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class JwtService {

    private final SecretKey claveSecreta;
    private final long tiempoExpiracion;

    public JwtService(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.expiration}") long tiempoExpiracion) {

        this.claveSecreta = Keys.hmacShaKeyFor(
                secret.getBytes(StandardCharsets.UTF_8)
        );

        this.tiempoExpiracion = tiempoExpiracion;
    }

    public String generarToken(
            String email,
            String rol,
            Integer numRut) {

        Date ahora = new Date();

        Date expiracion = new Date(
                ahora.getTime() + tiempoExpiracion
        );

        return Jwts.builder()
                .subject(email)
                .claim("rol", rol)
                .claim("numRut", numRut)
                .issuedAt(ahora)
                .expiration(expiracion)
                .signWith(claveSecreta)
                .compact();
    }

    public Claims obtenerClaims(String token) {

        return Jwts.parser()
                .verifyWith(claveSecreta)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String obtenerEmail(String token) {
        return obtenerClaims(token).getSubject();
    }

    public String obtenerRol(String token) {
        return obtenerClaims(token).get(
                "rol", String.class
        );
    }

    public Integer obtenerNumRut(String token) {
        return obtenerClaims(token).get(
                "numRut", Integer.class
        );
    }

    public boolean validarToken(String token) {
        try {
            obtenerClaims(token);
            return true;
        } catch (io.jsonwebtoken.JwtException
                 | IllegalArgumentException e) {
            return false;
        }
    }
}
