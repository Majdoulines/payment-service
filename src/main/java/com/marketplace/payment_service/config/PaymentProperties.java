package com.marketplace.payment_service.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;
import java.time.Duration;

/**
 * Parametres metier lus dans application.properties (prefixe "payment.").
 *
 * @param commissionRate       taux de commission (0.05 = 5 %)             - RG03
 * @param commissionMinimum    commission minimum (0.40 USD)                - RG03
 * @param maxAmount            montant maximum par paiement (5000 USD)      - RG02
 * @param releaseAfterDelivery deblocage apres livraison (5 jours)          - RG06
 * @param releaseAfterShipping deblocage apres expedition (15 jours)        - RG06
 * @param pendingExpiration    expiration d'un paiement EN_ATTENTE (30 min) - RG07
 * @param minPayout            versement minimum (1 USD)                    - RG20
 */
@ConfigurationProperties(prefix = "payment")
public record PaymentProperties(
        BigDecimal commissionRate,
        BigDecimal commissionMinimum,
        BigDecimal maxAmount,
        Duration releaseAfterDelivery,
        Duration releaseAfterShipping,
        Duration pendingExpiration,
        BigDecimal minPayout
) {
}