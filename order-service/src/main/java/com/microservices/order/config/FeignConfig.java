package com.microservices.order.config;

import feign.Logger;
import feign.codec.ErrorDecoder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FeignConfig {

    @Bean
    Logger.Level feignLoggerLevel() {
        return Logger.Level.BASIC;
    }

    @Bean
    ErrorDecoder errorDecoder() {
        return new CustomErrorDecoder();
    }

    public static class CustomErrorDecoder implements ErrorDecoder {
        @Override
        public Exception decode(String methodKey, feign.Response response) {
            switch (response.status()) {
                case 400:
                    return new RuntimeException("Bad Request");
                case 404:
                    return new RuntimeException("Service not found");
                case 500:
                    return new RuntimeException("Internal Server Error");
                default:
                    return new RuntimeException("Unknown error occurred");
            }
        }
    }
} 