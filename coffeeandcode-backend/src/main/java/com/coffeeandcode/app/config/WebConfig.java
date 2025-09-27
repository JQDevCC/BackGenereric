package com.coffeeandcode.app.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${app.storage.local-root}")
    private String localRoot;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String absolutePath = Path.of(localRoot).toAbsolutePath().toUri().toString(); // "file:/.../uploads/"
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(absolutePath);
    }
}