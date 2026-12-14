package com.veterinaria.ms_servicios.config;

<<<<<<< HEAD
import io.swagger.v3.oas.models.OpenAPI;
=======
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
>>>>>>> 2570680c3ec26c9e90600f3eda85bdd1f74addfb
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {
    @Bean
    OpenAPI openAPI() {
<<<<<<< HEAD
        return new OpenAPI().servers(List.of(new Server().url("/")));
=======
        return new OpenAPI()
                .info(new Info().title("API de servicios veterinarios").version("1.0"))
                .servers(List.of(new Server().url("/").description("Origen actual (Gateway o servicio local)")))
                .components(new Components().addSecuritySchemes("bearerAuth",
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")));
>>>>>>> 2570680c3ec26c9e90600f3eda85bdd1f74addfb
    }
}
