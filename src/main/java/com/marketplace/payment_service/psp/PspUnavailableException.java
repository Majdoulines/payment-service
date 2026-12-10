package com.marketplace.payment_service.psp;

/** Le PSP ne repond pas. */
public class PspUnavailableException extends RuntimeException {

    public PspUnavailableException(String message) {
        super(message);
    }
}