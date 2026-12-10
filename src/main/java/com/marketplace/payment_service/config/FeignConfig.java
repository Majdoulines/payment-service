package com.marketplace.payment_service.config;

import feign.RequestInterceptor;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Active OpenFeign uniquement en mode "microservices" (profil different de standalone).
 */
@Configuration
@Profile("!standalone")
@EnableFeignClients(basePackages = "com.marketplace.payment.client")
public class FeignConfig {

    /** Transmet le JWT de la requete en cours aux autres microservices. */
    @Bean
    public RequestInterceptor authorizationForwarder() {
        return template -> {
            if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
                String authorization = attributes.getRequest().getHeader("Authorization");
                if (authorization != null) {
                    template.header("Authorization", authorization);
                }
            }
        };
    }
}