package cl.duoc.sonidovivo.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI sonidoVivoOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API REST Sonido Vivo — Tienda de Instrumentos Musicales")
                        .description("Backend Spring Boot simplificado para DSY1104")
                        .version("1.0.0")
                        .contact(new Contact().name("Equipo Sonido Vivo").email("soporte@sonidovivo.cl")));
    }
}