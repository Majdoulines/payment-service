package com.marketplace.payment_service.integration;

/** Corps envoye a order-service pour changer le statut d'une commande. */
public record OrderStatusUpdate(String status) {
}