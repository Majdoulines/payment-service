package com.marketplace.payment_service.integration;

import com.marketplace.payment_service.exception.BusinessException;
import com.marketplace.payment_service.integration.OrderGateway;
import com.marketplace.payment_service.integration.OrderInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Simulation de order-service (profil "standalone").
 *
 * Commandes de test :
 *  1001 : Ali achete a Karim, 120 + 8 USD          -> cas nominal
 *  1002 : Ali achete a Karim, 5 + 3 USD            -> commission minimum, refus de carte, remboursements
 *  1003 : Karim achete a Karim                     -> auto-achat interdit
 *  1004 : Ali achete a Karim, 6000 USD             -> montant trop eleve
 *  1005 : le fraudeur (banni) achete a Karim       -> utilisateur banni
 */
@Slf4j
@Component
@Profile("standalone")
public class FakeOrderGateway implements OrderGateway {

    private final Map<Long, OrderInfo> orders = new ConcurrentHashMap<>();

    public FakeOrderGateway() {
        add(1001L, 1L, 2L, "120.00", "8.00");
        add(1002L, 1L, 2L, "5.00", "3.00");
        add(1003L, 2L, 2L, "50.00", "5.00");
        add(1004L, 1L, 2L, "6000.00", "0.00");
        add(1005L, 4L, 2L, "40.00", "5.00");
    }

    private void add(Long id, Long buyerId, Long sellerId, String item, String shipping) {
        orders.put(id, new OrderInfo(id, buyerId, sellerId,
                new BigDecimal(item), new BigDecimal(shipping), "EN_ATTENTE_PAIEMENT"));
    }

    @Override
    public OrderInfo getOrder(Long orderId) {
        OrderInfo order = orders.get(orderId);
        if (order == null) {
            throw BusinessException.notFound("ORDER_NOT_FOUND", "Commande introuvable : " + orderId);
        }
        return order;
    }

    @Override
    public void updateStatus(Long orderId, String status) {
        OrderInfo o = getOrder(orderId);
        orders.put(orderId, new OrderInfo(o.id(), o.buyerId(), o.sellerId(),
                o.itemAmount(), o.shippingAmount(), status));
        log.info("[ORDER-SERVICE simule] Commande {} -> {}", orderId, status);
    }
}