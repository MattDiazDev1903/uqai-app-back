package com.uqai.app.movement.controller;

import com.uqai.app.movement.dto.MovementResponse;
import com.uqai.app.movement.service.MovementService;
import com.uqai.app.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/movements")
@Tag(name = "Movimientos", description = "Consulta de movimientos (PAGO | DEVOLUCION) que afectan el saldo de una cuenta")
public class MovementController {

    private final MovementService movementService;

    public MovementController(MovementService movementService) {
        this.movementService = movementService;
    }

    @GetMapping("/account/{accountId}")
    @Operation(summary = "Listar movimientos por cuenta", description = "Devuelve los movimientos de una cuenta ordenados del más reciente al más antiguo.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Movimientos obtenidos correctamente")
    public ResponseEntity<ApiResponse<List<MovementResponse>>> findByAccount(@Parameter(description = "ID de la cuenta", example = "1") @PathVariable Long accountId) {
        return ApiResponse.ok(movementService.findByAccountId(accountId));
    }
}
