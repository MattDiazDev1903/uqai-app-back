package com.uqai.app.payment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

@Schema(description = "Solicitud para registrar un pago hacia un comercio")
public record CreatePaymentRequest(
        @Schema(description = "ID de la cuenta origen", example = "1")
        @NotNull Long accountId,
        @Schema(description = "ID del comercio destinatario", example = "1")
        @NotNull Long merchantId,
        @Schema(description = "Monto del pago (debe ser mayor a 0)", example = "125.50")
        @NotNull @Positive BigDecimal amount
) {
}
