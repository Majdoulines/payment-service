package com.marketplace.payment_service.integration;

import com.marketplace.payment_service.exception.BusinessException;
import com.marketplace.payment_service.psp.FakePspGateway;
import com.marketplace.payment_service.psp.PspDeclinedException;
import com.marketplace.payment_service.psp.PspUnavailableException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests sans Spring : verifie les commandes simulees et le PSP simule.
 */
class SimulationTest {

    private final FakeOrderGateway orders = new FakeOrderGateway();
    private final FakePspGateway psp = new FakePspGateway();

    @Test
    void commandeDeTestDisponible() {
        OrderInfo order = orders.getOrder(1001L);
        assertEquals(1L, order.buyerId());
        assertEquals(2L, order.sellerId());
        assertEquals(0, new BigDecimal("120.00").compareTo(order.itemAmount()));
        assertEquals("EN_ATTENTE_PAIEMENT", order.status());
    }

    @Test
    void commandeInconnue_404() {
        BusinessException ex = assertThrows(BusinessException.class, () -> orders.getOrder(9999L));
        assertEquals("ORDER_NOT_FOUND", ex.getCode());
    }

    @Test
    void changementDeStatutDeCommande() {
        orders.updateStatus(1002L, "PAYEE");
        assertEquals("PAYEE", orders.getOrder(1002L).status());
    }

    @Test
    void carteAcceptee() {
        String reference = psp.charge("tok_visa", new BigDecimal("137.60"));
        assertTrue(reference.startsWith("pi_"));
    }

    @Test
    void carteRefusee() {
        assertThrows(PspDeclinedException.class, () -> psp.charge("tok_refus", BigDecimal.TEN));
        assertThrows(PspDeclinedException.class, () -> psp.charge("tok_expire", BigDecimal.TEN));
        assertThrows(PspDeclinedException.class, () -> psp.charge("carte_sans_prefixe", BigDecimal.TEN));
    }

    @Test
    void pspEnPanne() {
        assertThrows(PspUnavailableException.class, () -> psp.charge("tok_panne", BigDecimal.TEN));
    }

    @Test
    void virementVersCompteFerme() {
        assertTrue(psp.transfer("****6789", BigDecimal.TEN).startsWith("tr_"));
        assertThrows(PspDeclinedException.class, () -> psp.transfer("****0000", BigDecimal.TEN));
    }
}