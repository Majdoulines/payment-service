package com.marketplace.payment_service.integration;

import com.marketplace.payment_service.client.OrderClient;
import com.marketplace.payment_service.exception.BusinessException;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** Appelle le vrai order-service via OpenFeign (mode microservices). */
@Component
@Profile("!standalone")
@RequiredArgsConstructor
public class FeignOrderGateway implements OrderGateway {

    private final OrderClient orderClient;

    @Override
    public OrderInfo getOrder(Long orderId) {
        try {
            return orderClient.getOrder(orderId);
        } catch (FeignException.NotFound e) {
            throw BusinessException.notFound("ORDER_NOT_FOUND", "Commande introuvable : " + orderId);
        } catch (RuntimeException e) {
            throw BusinessException.unavailable("DEPENDENCY_UNAVAILABLE", "order-service est indisponible.");
        }
    }

    @Override
    public void updateStatus(Long orderId, String status) {
        try {
            orderClient.updateStatus(orderId, new OrderStatusUpdate(status));
        } catch (RuntimeException e) {
            throw BusinessException.unavailable("DEPENDENCY_UNAVAILABLE", "order-service est indisponible.");
        }
    }
}
