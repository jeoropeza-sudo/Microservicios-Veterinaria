package cl.veterinaria.backend.dto;

import jakarta.validation.constraints.NotBlank;

public record ResponderConsultaRequest(
        @NotBlank(message = "La respuesta es obligatoria")
        String respuesta
) {
}
