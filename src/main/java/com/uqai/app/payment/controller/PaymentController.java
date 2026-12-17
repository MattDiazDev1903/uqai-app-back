package com.uqai.app.payment.controller;

import com.uqai.app.payment.dto.CreatePaymentRequest;
import com.uqai.app.payment.dto.PaymentResponse;
import com.uqai.app.payment.service.PaymentService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
@Tag(name = "Pagos", description = "Registro y consulta de pagos desde cuentas hacia comercios")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping
    @Operation(summary = "Listar pagos por cuenta", description = "Obtiene el historial de pagos realizados desde una cuenta.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Listado de pagos obtenido correctamente")
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> findByAccount(
            @Parameter(description = "ID de la cuenta", example = "1") @RequestParam Long accountId) {
        return ApiResponse.ok(paymentService.findByAccountId(accountId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener pago por ID", description = "Devuelve el detalle de un pago específico.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Pago encontrado")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Pago no encontrado", content = @Content(schema = @Schema(implementation = ApiError.class)))
    public ResponseEntity<ApiResponse<PaymentResponse>> findById(
            @Parameter(description = "ID del pago", example = "1") @PathVariable Long id) {
        return ApiResponse.ok("Ok", paymentService.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Realizar un pago", description = "Registra un pago desde una cuenta hacia un comercio validando saldo suficiente.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Pago registrado correctamente")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Datos de entrada inválidos", content = @Content(schema = @Schema(implementation = ApiError.class)))
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Cuenta o comercio no encontrado", content = @Content(schema = @Schema(implementation = ApiError.class)))
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Conflicto de concurrencia sobre la cuenta", content = @Content(schema = @Schema(implementation = ApiError.class)))
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "422", description = "Saldo insuficiente en la cuenta", content = @Content(schema = @Schema(implementation = ApiError.class)))
    public ResponseEntity<ApiResponse<PaymentResponse>> create(@Valid @RequestBody CreatePaymentRequest request) {
        return ApiResponse.created("Pago registrado correctamente", paymentService.create(request));
    }
}
