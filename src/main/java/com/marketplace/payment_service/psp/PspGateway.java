package com.marketplace.payment_service.psp;

import java.math.BigDecimal;

/**
 * Prestataire de paiement (PSP) : Stripe, PayPal...
 * Dans ce projet, il est simule par FakePspGateway.
 */
public interface PspGateway {

    /**
     * Debite la carte representee par le jeton.
     *
     * @return la reference de la transaction chez le PSP
     * @throws PspDeclinedException    paiement refuse (carte refusee, expiree...)
     * @throws PspUnavailableException PSP injoignable
     */
    String charge(String paymentToken, BigDecimal amount);

    /**
     * Rembourse (tout ou partie) une transaction. @return reference du remboursement
     */
    String refund(String pspReference, BigDecimal amount);

    /**
     * Vire de l'argent vers le compte du vendeur.
     *
     * @throws PspDeclinedException virement refuse (compte ferme...)
     */
    String transfer(String destination, BigDecimal amount);
}