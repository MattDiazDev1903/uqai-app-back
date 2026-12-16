package com.uqai.app.customer.controller;

import com.uqai.app.customer.dto.CustomerResponse;
import com.uqai.app.customer.service.CustomerService;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
@Tag(name = "Clientes", description = "Consulta de clientes titulares de cuentas bancarias")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping
    @Operation(summary = "Listar clientes", description = "Obtiene todos los clientes registrados.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Listado de clientes obtenido correctamente")
    public ResponseEntity<ApiResponse<List<CustomerResponse>>> findAll() {
        return ApiResponse.ok(customerService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener cliente por ID", description = "Devuelve los datos básicos de un cliente por su identificador.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Cliente encontrado")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Cliente no encontrado", content = @Content(schema = @Schema(implementation = ApiError.class)))
    public ResponseEntity<ApiResponse<CustomerResponse>> findById(@Parameter(description = "ID del cliente", example = "1") @PathVariable Long id) {
        return ApiResponse.ok(customerService.findById(id));
    }
}
