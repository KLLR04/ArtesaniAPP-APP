package com.example.ms_pedidos.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

// ==========================================
// SWAGGER / OPENAPI
// UI: http://localhost:8083/swagger-ui.html
// (o todos juntos en el gateway: http://localhost:8080/swagger-ui.html)
// ==========================================
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI pedidosOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("MS Pedidos - ArtesaniAPP")
                        .description("Carrito, compra e historial de pedidos (CLIENTE) y gestion de pedidos (ADMINISTRADOR). "
                                + "Use el token de POST /api/auth/login (ms-usuario) en el boton Authorize.")
                        .version("1.0"))
                // Ruta relativa: funciona tanto directo como a traves del API Gateway
                .servers(List.of(new Server().url("/")))
                .components(new Components().addSecuritySchemes("bearerAuth",
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }
}
