package com.collincorp.marketplace.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.utils.SpringDocUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;

import java.util.List;

@Configuration
public class OpenApiConfig {

    public OpenApiConfig() {
        // Fix Page<T> serialization and ignore Authentication param
        SpringDocUtils.getConfig()
                .replaceWithClass(Page.class, RestPage.class)
                .addRequestWrapperToIgnore(Authentication.class);
    }

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                        ))
                .info(new Info()
                        .title("Marketplace API")
                        .version("1.0")
                        .description("Phone Marketplace API"));
    }

    // Helps springdoc understand Spring Data Page structure
    static class RestPage<T> {
        private List<T> content;
        private int totalPages;
        private long totalElements;
        private int size;
        private int number;
        private boolean first;
        private boolean last;
        private boolean empty;
    }
}