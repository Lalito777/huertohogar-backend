package cl.duoc.huertohogar.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Swagger UI en http://localhost:8080/swagger-ui.html con botón "Authorize" para pegar el JWT. */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI huertoHogarOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("HuertoHogar API")
                        .version("v1")
                        .description("API REST de la tienda HuertoHogar: productos, categorías, usuarios, "
                                + "boletas y autenticación JWT por roles (Administrador, Vendedor, Cliente)."))
                .components(new Components().addSecuritySchemes("bearerAuth",
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")));
    }
}
