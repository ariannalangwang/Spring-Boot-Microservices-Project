package com.microservices.gateway.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.reactive.config.CorsRegistry;
import org.springframework.web.reactive.config.WebFluxConfigurer;

@Configuration
public class GlobalCorsConfig implements WebFluxConfigurer {
    
    @Override
    public void addCorsMappings(@NonNull CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("*")   // or lock to your domains
                .allowedMethods("*")   // allow ALL HTTP methods: GET, POST, PUT, DELETE, etc.
                .allowedHeaders("*")
                .allowCredentials(false);  // no credentials (cookies, auth headers) allowed
    }
}