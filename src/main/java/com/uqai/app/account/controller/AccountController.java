package com.uqai.app.account.controller;

import com.uqai.app.account.dto.AccountResponse;
import com.uqai.app.account.service.AccountService;
import com.uqai.app.shared.exception.ApiError;
import com.uqai.app.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
@Tag(name = "Cuentas", description = "Consulta de cuentas bancarias y sus saldos disponibles")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping
    @Operation(summary = "Listar cuentas por cliente", description = "Obtiene las cuentas y saldos asociados a un cliente.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Listado de cuentas obtenido correctamente")
    public ResponseEntity<ApiResponse<List<AccountResponse>>> findByCustomer(
            @Parameter(description = "ID del cliente titular", example = "1") @RequestParam Long customerId) {
        return ApiResponse.ok(accountService.findByCustomerId(customerId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener cuenta por ID", description = "Devuelve el detalle y saldo actual de una cuenta.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Cuenta encontrada")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Cuenta no encontrada", content = @Content(schema = @Schema(implementation = ApiError.class)))
    public ResponseEntity<ApiResponse<AccountResponse>> findById(
            @Parameter(description = "ID de la cuenta", example = "1") @PathVariable Long id) {
        return ApiResponse.ok(accountService.findById(id));
    }
}
