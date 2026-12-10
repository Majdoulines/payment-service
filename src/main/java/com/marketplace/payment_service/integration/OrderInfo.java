package com.marketplace.payment_service.integration;

import java.math.BigDecimal;

/**
 * Donnees d'une commande, telles que renvoyees par order-service (GET /api/orders/{id}).
 * status : EN_ATTENTE_PAIEMENT, PAYEE, EXPEDIEE, LIVREE, REMBOURSEE
 */
public record OrderInfo(Long id,
                        Long buyerId,
                        Long sellerId,
                        BigDecimal itemAmount,
                        BigDecimal shippingAmount,
                        String status) {
}