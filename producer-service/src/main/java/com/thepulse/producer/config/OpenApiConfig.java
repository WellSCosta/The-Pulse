package com.thepulse.producer.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI thePulseOpenAPI() {
        return new OpenAPI()
                .info(new Info().title("The Pulse Producer API")
                        .description(
                                "API responsável por receber requisições e disparar eventos de notificação via Kafka no projeto The Pulse.")
                        .version("v1.0.0")
                        .contact(new Contact().name("Wellington Costa").email("wellscostaofc@gmail.com")));
    }
}
