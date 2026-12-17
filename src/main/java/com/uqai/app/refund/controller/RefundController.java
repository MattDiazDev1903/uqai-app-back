package com.uqai.app.refund.controller;

import com.uqai.app.refund.dto.CreateRefundRequest;
import com.uqai.app.refund.dto.RefundResponse;
import com.uqai.app.refund.service.RefundService;
import com.uqai.app.shared.exception.ApiError;
import com.uqai.app.shared.response.ApiResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/refunds")
@Tag(name = "Devoluciones", description = "Gestión de devoluciones totales o parciales sobre pagos")
public class RefundController {

    private final RefundService refundService;

    public RefundController(RefundService refundService) {
        this.refundService = refundService;
    }

    @GetMapping("/payment/{paymentId}")
    @Operation(summary = "Listar devoluciones de un pago", description = "Obtiene todas las devoluciones registradas sobre un pago.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Listado de devoluciones obtenido correctamente")
    public ResponseEntity<ApiResponse<List<RefundResponse>>> findByPayment(
            @Parameter(description = "ID del pago", example = "1") @PathVariable Long paymentId) {
        return ApiResponse.ok(refundService.findByPaymentId(paymentId));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar una devolución", description = "Registra una devolución total o parcial sobre un pago validando que el acumulado no supere el monto pagado.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Devolución registrada correctamente")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Datos de entrada inválidos", content = @Content(schema = @Schema(implementation = ApiError.class)))
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Pago no encontrado", content = @Content(schema = @Schema(implementation = ApiError.class)))
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Conflicto de concurrencia sobre la cuenta", content = @Content(schema = @Schema(implementation = ApiError.class)))
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "422", description = "El monto total devuelto supera el monto del pago", content = @Content(schema = @Schema(implementation = ApiError.class)))
    public ResponseEntity<ApiResponse<RefundResponse>> create(@Valid @RequestBody CreateRefundRequest request) {
        return ApiResponse.created("Devolución registrada con éxito",refundService.create(request));
    }
}
