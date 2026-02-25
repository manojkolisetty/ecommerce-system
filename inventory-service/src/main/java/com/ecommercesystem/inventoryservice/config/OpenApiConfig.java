package com.ecommercesystem.inventoryservice.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI inventoryServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Inventory Service API")
                        .description("API for managing product inventory with batch tracking and expiry dates")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("E-Commerce System")
                                .email("support@ecommerce.com")));
    }
}

