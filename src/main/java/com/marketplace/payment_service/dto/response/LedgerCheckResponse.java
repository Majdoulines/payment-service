package com.marketplace.payment_service.dto.response;

import java.math.BigDecimal;

/** Verification RG19 : la somme des debits doit etre egale a la somme des credits. */
public record LedgerCheckResponse(BigDecimal totalDebits, BigDecimal totalCredits, boolean balanced) {
}