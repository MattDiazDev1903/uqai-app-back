package com.uqai.app.refund.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

@Schema(description = "Solicitud para registrar una devolución sobre un pago existente")
public record CreateRefundRequest(
        @Schema(description = "ID del pago a devolver", example = "1")
        @NotNull Long paymentId,
        @Schema(description = "Monto a devolver (debe ser mayor a 0)", example = "50.00")
        @NotNull @Positive BigDecimal amount
) {
}
