package com.ecologistics.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configuración de OpenAPI/Swagger para documentación automática
 */
@Configuration
public class OpenAPIConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("EcoLogistics Integration API")
                        .version("1.0.0")
                        .description(
                                "API REST de integración para EcoLogistics S.A.\n\n" +
                                        "Proporciona servicios de consulta y registro de envíos.\n\n" +
                                        "**Patrón de Integración**: File Transfer + Transform + API REST\n\n" +
                                        "**Stack Técnico**:\n" +
                                        "- Java 17\n" +
                                        "- Apache Camel 4.0\n" +
                                        "- Spring Boot 3.1.5\n\n" +
                                        "**Patrones Implementados**:\n" +
                                        "1. File Transfer - Lectura de CSV local\n" +
                                        "2. Transform - Conversión CSV → JSON\n" +
                                        "3. API Integration - Endpoints REST documentados"
                        )
                        .contact(new Contact()
                                .name("EcoLogistics Development Team")
                                .email("dev@ecologistics.com")
                                .url("https://www.ecologistics.com")
                        )
                        .license(new License()
                                .name("MIT")
                                .url("https://opensource.org/licenses/MIT")
                        )
                )
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8081")
                                .description("Development Server"),
                        new Server()
                                .url("http://api.ecologistics.local:8081")
                                .description("Local Environment"),
                        new Server()
                                .url("https://api.ecologistics.prod")
                                .description("Production Server (Future)")
                ));
    }
}
