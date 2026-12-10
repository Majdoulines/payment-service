package com.marketplace.payment_service.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Notifications aux utilisateurs.
 * Version simple : affichage dans la console (pas de Notification Service separe).
 */
@Slf4j
@Service
public class NotificationService {

    public void notify(Long userId, String message) {
        log.info("[NOTIFICATION -> utilisateur {}] {}", userId, message);
    }
}
