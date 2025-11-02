package com.microservices.gateway.config;

import com.microservices.gateway.util.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);
    private final JwtUtil jwtUtil;
    
    public JwtAuthenticationFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getPath().value();

        logger.debug("Processing request for path: {}", path);

        // Skip authentication for public endpoints
        if (isPublicEndpoint(path, request.getMethod())) {
            logger.debug("Path {} ({}) is public, skipping authentication", path, request.getMethod());
            return chain.filter(exchange);
        }

        logger.debug("Path {} requires authentication", path);

        // Extract token from Authorization header
        String token = extractTokenFromRequest(request);
        
        if (!StringUtils.hasText(token)) {
            logger.warn("No token provided for protected path: {}", path);
            return onError(exchange, "No token provided", HttpStatus.UNAUTHORIZED);
        }

        logger.debug("Token extracted successfully for path: {}", path);

        // Validate token
        if (!jwtUtil.validateToken(token)) {
            logger.warn("Invalid or expired token for path: {}", path);
            return onError(exchange, "Invalid or expired token", HttpStatus.UNAUTHORIZED);
        }

        logger.debug("Token validated successfully for path: {}", path);

        // Extract user information and add to headers for downstream services
        try {
            String email = jwtUtil.extractEmail(token);
            List<String> roles = jwtUtil.extractRoles(token);

            logger.debug("Extracted email: {}, roles: {} for path: {}", email, roles, path);

            ServerHttpRequest modifiedRequest = request.mutate()
                    .header("X-User-Email", email)
                    .header("X-User-Roles", String.join(",", roles))
                    .build();

            logger.debug("Added headers X-User-Email: {}, X-User-Roles: {} for path: {}", email, String.join(",", roles), path);

            return chain.filter(exchange.mutate().request(modifiedRequest).build());
        } catch (Exception e) {
            logger.error("Token processing error for path: {}", path, e);
            return onError(exchange, "Token processing error", HttpStatus.UNAUTHORIZED);
        }
    }

    private boolean isPublicEndpoint(String path, HttpMethod method) {
        // Always public endpoints (regardless of HTTP method)
        if (path.startsWith("/api/accounts/register") ||
            path.startsWith("/api/accounts/login") ||
            path.startsWith("/api/accounts/health") ||
            path.startsWith("/api/products/health") ||
            path.startsWith("/api/orders/health") ||
            path.startsWith("/api/payments/health") ||
            path.startsWith("/swagger-ui") ||
            path.startsWith("/api-docs") ||
            path.startsWith("/v3/api-docs") ||
            path.startsWith("/webjars") ||
            path.startsWith("/actuator") ||
            path.equals("/v3/api-docs/swagger-config")) {
            return true;
        }
        
        // Product endpoints - only GET methods are public
        if (HttpMethod.GET.equals(method)) {
            return path.equals("/api/products") ||  // GET all products
                   path.matches("/api/products/[^/]+$") ||  // GET single product by ID
                   path.matches("/api/products/availability/[^/]+");  // GET availability check
        }
        
        // All other endpoints require authentication
        return false;
    }

    private String extractTokenFromRequest(ServerHttpRequest request) {
        String bearerToken = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }

    private Mono<Void> onError(ServerWebExchange exchange, String message, HttpStatus status) {
        exchange.getResponse().setStatusCode(status);
        return exchange.getResponse().setComplete();
    }

    @Override
    public int getOrder() {
        return -100; // High priority filter
    }
} 