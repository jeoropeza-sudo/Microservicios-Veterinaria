package com.veterinaria.ms_reserva.dto;

import jakarta.validation.constraints.NotBlank;

public record ResponderReservaRequest(
        @NotBlank(message = "La respuesta es obligatoria")
        String respuesta
) {
}
