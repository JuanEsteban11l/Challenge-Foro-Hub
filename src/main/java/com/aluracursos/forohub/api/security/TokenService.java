package com.aluracursos.forohub.api.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

// Crea y comprueba los tokens JWT: la "credencial" que el cliente envía después de iniciar sesión.
@Service
public class TokenService {

    private static final String EMISOR = "foro-hub";
    private static final Duration DURACION = Duration.ofHours(2);

    private final Algorithm algoritmo;

    public TokenService(@Value("${jwt.secret}") String secreto) {
        this.algoritmo = Algorithm.HMAC256(secreto);
    }

    public String generar(String login) {
        return JWT.create()
                .withIssuer(EMISOR)
                .withSubject(login)
                .withExpiresAt(Instant.now().plus(DURACION))
                .sign(algoritmo);
    }

    // Devuelve el usuario del token, o vacío si es falso, fue modificado o ya venció.
    public Optional<String> leerLogin(String token) {
        try {
            return Optional.ofNullable(JWT.require(algoritmo).withIssuer(EMISOR).build().verify(token).getSubject());
        } catch (JWTVerificationException e) {
            return Optional.empty();
        }
    }
}
