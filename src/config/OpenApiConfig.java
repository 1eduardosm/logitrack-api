package config;

import org.springframework.context.annotation.*;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI logitrackOpenAPI() {
        return new OpenAPI().info(new Info().title("LogiTrack API").version("1.0.0")
                .description("API REST de motoristas, veículos, entregas e CEP"));
    }
}