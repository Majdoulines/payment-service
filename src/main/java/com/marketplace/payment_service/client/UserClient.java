package com.marketplace.payment_service.client;

import com.marketplace.payment_service.integration.UserInfo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Client OpenFeign vers user-service.
 * "user-service" est le nom sous lequel le service est enregistre dans Eureka.
 */
@FeignClient(name = "user-service")
public interface UserClient {

    @GetMapping("/api/users/{id}")
    UserInfo getUser(@PathVariable("id") Long id);
}
