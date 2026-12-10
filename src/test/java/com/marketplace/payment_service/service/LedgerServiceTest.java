package com.marketplace.payment_service.service;

import com.marketplace.payment_service.enums.LedgerAccount;
import com.marketplace.payment_service.repository.LedgerEntryRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static com.marketplace.payment_service.service.LedgerService.credit;
import static com.marketplace.payment_service.service.LedgerService.debit;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class LedgerServiceTest {

    @Autowired
    private LedgerService ledgerService;

    @Autowired
    private LedgerEntryRepository repository;

    @Test
    void ecritureEquilibreeEnregistree() {
        BigDecimal total = new BigDecimal("137.60");

        ledgerService.record(1L, "PAIEMENT", List.of(
                debit(LedgerAccount.BUYER, total, 1L),
                credit(LedgerAccount.ESCROW, total, null)));

        assertEquals(2, repository.findByPaymentIdOrderByIdAsc(1L).size());
        assertTrue(ledgerService.check().balanced());
    }

    @Test
    void deblocageAvecCommissionEtTaxe() {
        // Sequestre 137,60 -> vendeur 122 + commission 6 + taxe 9,60
        ledgerService.record(2L, "DEBLOCAGE", List.of(
                debit(LedgerAccount.ESCROW, new BigDecimal("137.60"), null),
                credit(LedgerAccount.SELLER_BALANCE, new BigDecimal("122.00"), 2L),
                credit(LedgerAccount.PLATFORM_REVENUE, new BigDecimal("6.00"), null),
                credit(LedgerAccount.TAX, new BigDecimal("9.60"), null)));

        assertEquals(4, repository.findByPaymentIdOrderByIdAsc(2L).size());
        assertTrue(ledgerService.check().balanced());
    }

    @Test
    void ecritureDesequilibreeRefusee() {
        assertThrows(IllegalStateException.class, () ->
                ledgerService.record(3L, "ERREUR", List.of(
                        debit(LedgerAccount.BUYER, new BigDecimal("100"), 1L),
                        credit(LedgerAccount.ESCROW, new BigDecimal("90"), null))));

        assertTrue(repository.findByPaymentIdOrderByIdAsc(3L).isEmpty());
    }

    @Test
    void lignesAZeroIgnorees() {
        ledgerService.record(4L, "PAIEMENT", List.of(
                debit(LedgerAccount.BUYER, new BigDecimal("50"), 1L),
                credit(LedgerAccount.ESCROW, new BigDecimal("50"), null),
                credit(LedgerAccount.TAX, BigDecimal.ZERO, null)));

        assertEquals(2, repository.findByPaymentIdOrderByIdAsc(4L).size());
    }
}