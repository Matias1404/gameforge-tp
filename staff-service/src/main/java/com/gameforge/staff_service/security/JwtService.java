package com.gameforge.staff_service.security;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

    private final SecretKey clave;
    private final long duracionMs;

    public JwtService(
            @Value("${jwt.secret}") String secreto,
            @Value("${jwt.expiracion-ms}") long duracionMs) {
        this.clave = Keys.hmacShaKeyFor(secreto.getBytes());
        this.duracionMs = duracionMs;
    }

    public String generarToken(String usuario) {
        Date ahora = new Date();

        return Jwts.builder()
                .subject(usuario)
                .issuedAt(ahora)
                .expiration(new Date(ahora.getTime() + duracionMs))
                .signWith(clave)
                .compact();
    }

    public String extraerUsuario(String token) {
        Claims datos = Jwts.parser()
                .verifyWith(clave)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        return datos.getSubject();
    }
}
