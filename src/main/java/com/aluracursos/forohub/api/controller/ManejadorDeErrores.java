package com.aluracursos.forohub.api.controller;

import com.aluracursos.forohub.api.model.exception.UsuarioDuplicadoException;
import com.aluracursos.forohub.api.model.exception.ValidarNoDuplicadoTopicoException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;
import java.util.TreeMap;

// Convierte cada error de Java en una respuesta HTTP clara para quien usa la API.
@RestControllerAdvice
public class ManejadorDeErrores {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> datosInvalidos(MethodArgumentNotValidException e) {
        Map<String, String> errores = new TreeMap<>();
        e.getFieldErrors().forEach(error -> errores.put(error.getField(), error.getDefaultMessage()));
        return errores;
    }

    @ExceptionHandler({ValidarNoDuplicadoTopicoException.class, UsuarioDuplicadoException.class})
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, String> duplicado(RuntimeException e) {
        return Map.of("error", e.getMessage());
    }

    // El mismo mensaje si falla el usuario o la clave, para no revelar qué usuarios existen.
    @ExceptionHandler(AuthenticationException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Map<String, String> credencialesInvalidas(AuthenticationException e) {
        return Map.of("error", "Usuario o clave incorrectos");
    }
}
