package com.marketplace.payment_service.repository;

import com.marketplace.payment_service.entity.Payment;
import com.marketplace.payment_service.enums.PaymentStatus;
import com.marketplace.payment_service.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifie que les tables sont creees et que les requetes des repositories fonctionnent.
 * @Transactional : chaque test est annule a la fin (la base reste vide).
 */
@SpringBootTest
@Transactional
class PaymentRepositoryTest {

    @Autowired
    private PaymentRepository paymentRepository;

    @Test
    void enregistrerEtRetrouverUnPaiement() {
        Payment saved = paymentRepository.save(newPayment(1001L, "cle-test-1"));

        assertNotNull(saved.getId(), "l'id doit etre genere par la base");
        assertNotNull(saved.getCreatedAt(), "la date de creation doit etre remplie par @PrePersist");

        Payment found = paymentRepository.findByIdempotencyKey("cle-test-1").orElseThrow();
        assertEquals(1001L, found.getOrderId());
        assertEquals(0, new BigDecimal("137.60").compareTo(found.getTotalAmount()));
    }

    @Test
    void commandeDejaPayee() {
        Payment p = newPayment(2002L, "cle-test-2");
        p.setStatus(PaymentStatus.SEQUESTRE);
        paymentRepository.save(p);

        assertTrue(paymentRepository.existsByOrderIdAndStatusIn(2002L, PaymentStatus.ACTIVE));
        assertFalse(paymentRepository.existsByOrderIdAndStatusIn(9999L, PaymentStatus.ACTIVE));
    }

    @Test
    void paiementsDUnAcheteur() {
        paymentRepository.save(newPayment(3001L, "cle-test-3"));
        paymentRepository.save(newPayment(3002L, "cle-test-4"));

        List<Payment> payments = paymentRepository.findByBuyerIdOrderByCreatedAtDesc(1L);
        assertEquals(2, payments.size());
    }

    @Test
    void transitionInterditeRefusee() {
        Payment p = newPayment(4001L, "cle-test-5");
        p.setStatus(PaymentStatus.VERSE);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> p.transitionTo(PaymentStatus.SEQUESTRE));
        assertEquals("INVALID_STATUS_TRANSITION", ex.getCode());
    }

    /** Paiement de test : 120 + 8 + 9,60 de taxe = 137,60 USD. */
    private Payment newPayment(Long orderId, String key) {
        Payment p = new Payment();
        p.setOrderId(orderId);
        p.setBuyerId(1L);
        p.setSellerId(2L);
        p.setItemAmount(new BigDecimal("120.00"));
        p.setShippingAmount(new BigDecimal("8.00"));
        p.setTaxAmount(new BigDecimal("9.60"));
        p.setTotalAmount(new BigDecimal("137.60"));
        p.setFeeAmount(new BigDecimal("6.00"));
        p.setNetAmount(new BigDecimal("122.00"));
        p.setIdempotencyKey(key);
        p.setStatus(PaymentStatus.EN_ATTENTE);
        return p;
    }
}