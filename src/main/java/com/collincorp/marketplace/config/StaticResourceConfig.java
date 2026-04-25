package com.collincorp.marketplace.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.*;

@Configuration
public class StaticResourceConfig implements WebMvcConfigurer {

    @Override
    public void configurePathMatch(PathMatchConfigurer configurer) {
        // springdoc currently registers a Swagger UI resource pattern that
        // is incompatible with Spring MVC's PathPatternParser on this stack.
        // Falling back to Ant-style matching keeps the API and docs stable.
        configurer.setPatternParser(null);
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {

        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:uploads/");
    }
}
