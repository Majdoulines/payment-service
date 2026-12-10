package com.marketplace.payment_service.service;

import com.marketplace.payment_service.config.PaymentProperties;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

/**
 * Calcul des montants d'un paiement : taxe, total, commission, net vendeur.
 */
@Component
public class FeeCalculator {

    /** Taux de taxe de vente simplifies par Etat americain (RG22). */
    private static final Map<String, BigDecimal> TAX_RATES = Map.of(
            "NY", new BigDecimal("0.08"),
            "CA", new BigDecimal("0.0725"),
            "TX", new BigDecimal("0.0625"),
            "FL", new BigDecimal("0.06"),
            "WA", new BigDecimal("0.065"),
            "IL", new BigDecimal("0.0625")
    );
    private static final BigDecimal DEFAULT_TAX_RATE = new BigDecimal("0.05");

    private final PaymentProperties properties;

    public FeeCalculator(PaymentProperties properties) {
        this.properties = properties;
    }

    /** RG03 : commission = max(5 % du prix de l'article ; 0,40 USD), arrondie au centime superieur. */
    public BigDecimal commission(BigDecimal itemAmount) {
        BigDecimal fee = itemAmount.multiply(properties.commissionRate()).setScale(2, RoundingMode.UP);
        BigDecimal minimum = properties.commissionMinimum().setScale(2, RoundingMode.UP);
        return fee.max(minimum);
    }

    /** RG22 : taxe calculee sur le prix de l'article selon l'Etat de livraison. */
    public BigDecimal tax(BigDecimal itemAmount, String state) {
        BigDecimal rate = TAX_RATES.getOrDefault(state, DEFAULT_TAX_RATE);
        return itemAmount.multiply(rate).setScale(2, RoundingMode.HALF_UP);
    }

    /** Calcule tous les montants d'un paiement. */
    public Amounts compute(BigDecimal itemAmount, BigDecimal shippingAmount, String state) {
        BigDecimal item = itemAmount.setScale(2, RoundingMode.HALF_UP);
        BigDecimal shipping = shippingAmount.setScale(2, RoundingMode.HALF_UP);
        BigDecimal tax = tax(item, state);
        BigDecimal total = item.add(shipping).add(tax);
        BigDecimal fee = commission(item);
        BigDecimal net = item.add(shipping).subtract(fee);   // RG04
        return new Amounts(item, shipping, tax, total, fee, net);
    }

    public record Amounts(BigDecimal item,
                          BigDecimal shipping,
                          BigDecimal tax,
                          BigDecimal total,
                          BigDecimal fee,
                          BigDecimal net) {
    }
}