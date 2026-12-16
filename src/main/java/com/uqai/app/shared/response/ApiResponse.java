package com.uqai.app.shared.response;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;

@Schema(description = "Respuesta estándar de la API")
public record ApiResponse<T>(
        @Schema(description = "Código HTTP", example = "200")
        int status,
        @Schema(description = "Mensaje descriptivo", example = "Operación realizada correctamente")
        String message,
        @Schema(description = "Datos de la respuesta")
        T data,
        @Schema(description = "Fecha y hora de la respuesta")
        LocalDateTime timestamp
) {
    public ApiResponse(int status, String message, T data) {
        this(status, message, data, LocalDateTime.now());
    }

    public static <T> ResponseEntity<ApiResponse<T>> ok(T data) {
        return ok("Operación realizada correctamente", data);
    }

    public static <T> ResponseEntity<ApiResponse<T>> ok(String message, T data) {
        return of(HttpStatus.OK, message, data);
    }

    public static <T> ResponseEntity<ApiResponse<T>> created(T data) {
        return created("Recurso creado correctamente", data);
    }

    public static <T> ResponseEntity<ApiResponse<T>> created(String message, T data) {
        return of(HttpStatus.CREATED, message, data);
    }

    public static <T> ResponseEntity<ApiResponse<T>> updated(T data) {
        return ok("Recurso actualizado correctamente", data);
    }

    public static ResponseEntity<ApiResponse<Void>> deleted() {
        return deleted("Recurso eliminado correctamente");
    }

    public static ResponseEntity<ApiResponse<Void>> deleted(String message) {
        return of(HttpStatus.OK, message, null);
    }

    public static ResponseEntity<Void> noContent() {
        return ResponseEntity.noContent().build();
    }

    public static <T> ResponseEntity<ApiResponse<T>> of(HttpStatus status, String message, T data) {
        return ResponseEntity.status(status)
                .body(new ApiResponse<>(status.value(), message, data));
    }
}
