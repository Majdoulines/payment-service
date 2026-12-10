package com.marketplace.payment_service.psp;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Simulation d'un PSP (comme le mode test de Stripe). Le resultat depend du jeton :
 *
 *  tok_visa, tok_mastercard, tok_... -> paiement accepte
 *  tok_refus                         -> carte refusee (402)
 *  tok_expire                        -> carte expiree (402)
 *  tok_panne                         -> PSP indisponible (503)
 *
 * Virement : un compte dont le numero se termine par 0000 est considere comme ferme.
 */
@Slf4j
@Component
public class FakePspGateway implements PspGateway {

    @Override
    public String charge(String paymentToken, BigDecimal amount) {
        if (paymentToken == null || !paymentToken.startsWith("tok_")) {
            throw new PspDeclinedException("Jeton de paiement invalide.");
        }
        switch (paymentToken) {
            case "tok_refus" -> throw new PspDeclinedException("Carte refusee par la banque.");
            case "tok_expire" -> throw new PspDeclinedException("Carte expiree.");
            case "tok_panne" -> throw new PspUnavailableException("Le prestataire de paiement ne repond pas.");
            default -> {
                // jeton accepte
            }
        }
        String reference = "pi_" + shortId();
        log.info("[PSP simule] Debit de {} USD accepte ({})", amount, reference);
        return reference;
    }

    @Override
    public String refund(String pspReference, BigDecimal amount) {
        String reference = "re_" + shortId();
        log.info("[PSP simule] Remboursement de {} USD sur {} ({})", amount, pspReference, reference);
        return reference;
    }

    @Override
    public String transfer(String destination, BigDecimal amount) {
        if (destination != null && destination.endsWith("0000")) {
            throw new PspDeclinedException("Virement refuse : compte bancaire ferme.");
        }
        String reference = "tr_" + shortId();
        log.info("[PSP simule] Virement de {} USD vers {} ({})", amount, destination, reference);
        return reference;
    }

    private static String shortId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 16);
    }
}