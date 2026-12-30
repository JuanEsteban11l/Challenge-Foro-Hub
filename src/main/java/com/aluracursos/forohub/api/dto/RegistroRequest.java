package com.aluracursos.forohub.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegistroRequest(
        @NotBlank(message = "es obligatorio") @Size(max = 255, message = "admite 255 caracteres como máximo") String login,
        @NotBlank(message = "es obligatoria") @Size(min = 8, max = 64, message = "debe tener entre 8 y 64 caracteres") String clave) {
}
