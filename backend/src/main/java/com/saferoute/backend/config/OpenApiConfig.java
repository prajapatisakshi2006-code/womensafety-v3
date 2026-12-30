package com.saferoute.backend.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI safeRouteOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("SafeRoute Women's Safety Navigation API")
                        .description("REST API backend for SafeRoute College Project. Handles Emergency Contacts, Live GPS SOS Alerts, and Safe Haven (Police & Hospital) geolocation services.")
                        .version("v3.0.0")
                        .contact(new Contact()
                                .name("SafeRoute Engineering Team")
                                .email("saferoute.project@college.edu"))
                        .license(new License().name("Apache 2.0").url("https://springdoc.org")));
    }
}
