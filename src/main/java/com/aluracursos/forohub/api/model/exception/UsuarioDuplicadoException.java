package com.aluracursos.forohub.api.model.exception;

public class UsuarioDuplicadoException extends RuntimeException {
    public UsuarioDuplicadoException(String error) {
        super(error);
    }
}
