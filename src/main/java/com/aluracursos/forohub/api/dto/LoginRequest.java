package com.aluracursos.forohub.api.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "es obligatorio") String login,
        @NotBlank(message = "es obligatoria") String clave) {
}
