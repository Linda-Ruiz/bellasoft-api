package com.bellasoft.api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI bellasoftOpenApi() {
        return new OpenAPI().info(new Info()
                .title("BellaSoft API")
                .version("1.0.0")
                .description("API REST del sistema de gestión para clínica estética BellaSoft"));
    }
}
