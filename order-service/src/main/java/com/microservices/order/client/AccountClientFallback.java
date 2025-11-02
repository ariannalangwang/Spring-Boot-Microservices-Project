package com.microservices.order.client;

import com.microservices.order.exception.AccountServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class AccountClientFallback implements AccountClient {

    private static final Logger log = LoggerFactory.getLogger(AccountClientFallback.class);
    
    @Override
    public Long getUserIdByEmail(String email) {
        log.error("Account service is unavailable. Cannot retrieve user ID for email: {}", email);
        
        // Throw exception for account service fallback as we cannot safely assume user data
        // This prevents order operations with potentially incorrect user information
        throw new AccountServiceException("Account service is unavailable. Unable to retrieve user ID for email: " + email);
    }
}
