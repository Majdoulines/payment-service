package com.marketplace.payment_service.integration;

/**
 * Acces aux commandes.
 * Deux implementations : FakeOrderGateway (simulation) et FeignOrderGateway (vrai order-service).
 */
public interface OrderGateway {

    OrderInfo getOrder(Long orderId);

    void updateStatus(Long orderId, String status);
}