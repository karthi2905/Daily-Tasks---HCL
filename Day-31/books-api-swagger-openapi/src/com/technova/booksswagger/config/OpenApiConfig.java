package com.technova.booksswagger.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configures OpenAPI 3.0 metadata and server definitions for the Books API.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI booksOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("TechNova Books Catalog API")
                        .version("1.0.0")
                        .description("RESTful Books API documented with OpenAPI 3.0 / Swagger UI, featuring "
                                + "field descriptions, realistic request/response examples, ISBN validation, "
                                + "and RFC 9457 ProblemDetail error schemas.")
                        .contact(new Contact()
                                .name("TechNova API Team")
                                .email("api-support@technova.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Local Development Server")
                ));
    }
}
