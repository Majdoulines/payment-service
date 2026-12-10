package com.marketplace.payment_service.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Active les taches planifiees (@Scheduled) et la lecture de PaymentProperties.
 */
@Configuration
@EnableScheduling
@EnableConfigurationProperties(PaymentProperties.class)
public class AppConfig {
}