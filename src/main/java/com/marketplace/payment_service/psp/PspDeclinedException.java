package com.marketplace.payment_service.psp;

/** Operation refusee par le PSP (carte refusee, compte ferme...). */
public class PspDeclinedException extends RuntimeException {

    public PspDeclinedException(String message) {
        super(message);
    }
}