package com.uqai.app.merchant.controller;

import com.uqai.app.merchant.dto.MerchantResponse;
import com.uqai.app.merchant.service.MerchantService;
import com.uqai.app.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/merchants")
@Tag(name = "Comercios", description = "Catálogo de comercios destinatarios de pagos")
public class MerchantController {

    private final MerchantService merchantService;

    public MerchantController(MerchantService merchantService) {
        this.merchantService = merchantService;
    }

    @GetMapping
    @Operation(summary = "Listar comercios", description = "Obtiene todos los comercios disponibles para recibir pagos.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Listado de comercios obtenido correctamente")
    public ResponseEntity<ApiResponse<List<MerchantResponse>>> findAll() {
        return ApiResponse.ok(merchantService.findAll());
    }
}
