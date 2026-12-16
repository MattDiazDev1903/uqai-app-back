package com.uqai.app.shared.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI bankingOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("API Bancaria - Pagos y Devoluciones")
                        .version("1.0.0")
                        .description("API REST para la gestión de clientes, cuentas, comercios, pagos, devoluciones y movimientos bancarios. Diseñada para ser consumida por la aplicación web Angular y por sistemas internos del banco.")
                        .contact(new Contact().name("Equipo Bancario UQAI")))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Servidor local de desarrollo")
                ));
    }
}
