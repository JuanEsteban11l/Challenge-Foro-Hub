package com.aluracursos.forohub.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Lo único que el cliente puede enviar al crear o editar un tópico. No incluye el id a propósito.
public record TopicRequest(
        @NotBlank(message = "es obligatorio") @Size(max = 255, message = "admite 255 caracteres como máximo") String title,
        @NotBlank(message = "es obligatorio") @Size(max = 10000, message = "admite 10000 caracteres como máximo") String content) {
}
