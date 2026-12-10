package com.marketplace.payment_service.service;

import com.marketplace.payment_service.config.PaymentProperties;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Verifie l'exemple de calcul de la SFD (chapitre "Regles de gestion").
 */
class FeeCalculatorTest {

    private final FeeCalculator calculator = new FeeCalculator(new PaymentProperties(
            new BigDecimal("0.05"), new BigDecimal("0.40"), new BigDecimal("5000"),
            Duration.ofDays(5), Duration.ofDays(15), Duration.ofMinutes(30), new BigDecimal("1.00")));

    private static void assertMontant(String attendu, BigDecimal obtenu) {
        assertEquals(0, new BigDecimal(attendu).compareTo(obtenu),
                "attendu " + attendu + " mais obtenu " + obtenu);
    }

    @Test
    void exempleDeLaSfd_120dollars_NewYork() {
        FeeCalculator.Amounts a = calculator.compute(new BigDecimal("120"), new BigDecimal("8"), "NY");

        assertMontant("9.60", a.tax());      // 8 % de 120
        assertMontant("137.60", a.total());  // 120 + 8 + 9,60
        assertMontant("6.00", a.fee());      // 5 % de 120
        assertMontant("122.00", a.net());    // 120 + 8 - 6
    }

    @Test
    void commissionMinimum_40centimes() {
        assertMontant("0.40", calculator.commission(new BigDecimal("5.00")));  // 5 % = 0,25 -> minimum 0,40
        assertMontant("0.40", calculator.commission(new BigDecimal("8.00")));  // 5 % = 0,40 pile
        assertMontant("0.45", calculator.commission(new BigDecimal("9.00")));  // 5 % = 0,45
    }

    @Test
    void commissionArrondieAuCentimeSuperieur() {
        assertMontant("0.51", calculator.commission(new BigDecimal("10.01")));  // 0,5005 -> 0,51
    }

    @Test
    void taxeSelonLEtat() {
        assertMontant("7.25", calculator.tax(new BigDecimal("100"), "CA"));
        assertMontant("5.00", calculator.tax(new BigDecimal("100"), "ZZ"));  // Etat inconnu : 5 %
    }
}