package com.marketplace.payment_service.integration;

import com.marketplace.payment_service.client.UserClient;
import com.marketplace.payment_service.exception.BusinessException;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** Appelle le vrai user-service via OpenFeign (mode microservices). */
@Component
@Profile("!standalone")
@RequiredArgsConstructor
public class FeignUserGateway implements UserGateway {

    private final UserClient userClient;

    @Override
    public UserInfo getUser(Long userId) {
        try {
            return userClient.getUser(userId);
        } catch (FeignException.NotFound e) {
            throw BusinessException.notFound("USER_NOT_FOUND", "Utilisateur introuvable : " + userId);
        } catch (RuntimeException e) {
            throw BusinessException.unavailable("DEPENDENCY_UNAVAILABLE", "user-service est indisponible.");
        }
    }
}