package com.uqai.app.shared.exception;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "Respuesta estándar de error de la API")
public record ApiError(
        @Schema(description = "Código HTTP", example = "422")
        int status,
        @Schema(description = "Categoría del error", example = "Business Rule Violation")
        String error,
        @Schema(description = "Mensaje descriptivo", example = "Saldo insuficiente en la cuenta")
        String message,
        @Schema(description = "Fecha y hora del error")
        LocalDateTime timestamp,
        @Schema(description = "Detalles adicionales de validación")
        List<String> details
) {
    public ApiError(int status, String error, String message) {
        this(status, error, message, LocalDateTime.now(), List.of());
    }

    public ApiError(int status, String error, String message, List<String> details) {
        this(status, error, message, LocalDateTime.now(), details);
    }
}
