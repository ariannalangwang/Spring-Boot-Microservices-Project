package com.microservices.product.aspect;

import com.microservices.product.annotation.RequireRole;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.List;

@Aspect
@Component
public class AuthorizationAspect {

    @Around("@annotation(requireRole)")
    public Object checkAuthorization(ProceedingJoinPoint joinPoint, RequireRole requireRole) throws Throwable {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
        
        // Get roles from header (set by API Gateway)
        String rolesHeader = request.getHeader("X-User-Roles");
        
        if (rolesHeader == null || rolesHeader.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "No user roles found");
        }
        
        List<String> userRoles = Arrays.asList(rolesHeader.split(","));
        List<String> requiredRoles = Arrays.asList(requireRole.value());
        
        // Check if user has any of the required roles
        boolean hasPermission = userRoles.stream()
                .anyMatch(userRole -> requiredRoles.contains(userRole.trim()));
        
        if (!hasPermission) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, 
                "Access denied. Required roles: " + String.join(", ", requiredRoles));
        }
        
        return joinPoint.proceed();
    }
}
