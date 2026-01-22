package com.hiberus.bank.hiberus_banking.config;

import java.util.List;

import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Hiberus Banking API")
                        .version("1.0.0")
                        .description(
                                "A RESTful banking API for payment initiation, following BIAN (Banking Industry Architecture Network) terminology and structure.")
                        .contact(new Contact()
                                .name("Hiberus Team")
                                .email("banking@hiberus.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0.html")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8080")
                                .description("Local Development Server")));
    }

    @Bean
    public GroupedOpenApi paymentOrdersApi() {
        return GroupedOpenApi.builder()
                .group("payment-orders")
                .pathsToMatch("/payment-initiation/**")
                .build();
    }
}
