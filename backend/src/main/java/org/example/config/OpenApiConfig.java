package org.example.config;

import io.swagger.v3.oas.models.OpenAPI;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI(){
        final String securitySchemeName ="bearerAuth";
        return new OpenAPI(
                .info(
                        new Info(
                                .title("File Management System API")
                        
                        )
                )
        )
    }
}
