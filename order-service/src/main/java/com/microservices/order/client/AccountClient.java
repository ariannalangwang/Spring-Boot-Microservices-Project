package com.microservices.order.client;

import com.microservices.order.config.FeignConfig;
 
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "account-service", configuration = FeignConfig.class, fallback = AccountClientFallback.class)
public interface AccountClient {

    @GetMapping("/api/accounts/user/email/{email}")
    Long getUserIdByEmail(@PathVariable("email") String email);
}
