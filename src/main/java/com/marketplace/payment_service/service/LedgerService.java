package com.marketplace.payment_service.service;

import com.marketplace.payment_service.dto.response.LedgerCheckResponse;
import com.marketplace.payment_service.entity.LedgerEntry;
import com.marketplace.payment_service.enums.Direction;
import com.marketplace.payment_service.enums.LedgerAccount;
import com.marketplace.payment_service.repository.LedgerEntryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Journal comptable en partie double : chaque operation ecrit des debits et des credits
 * dont les totaux sont egaux (RG19). Les lignes ne sont jamais modifiees (RG18).
 */
@Service
@RequiredArgsConstructor
public class LedgerService {

    private final LedgerEntryRepository repository;

    public record Line(LedgerAccount account, Direction direction, BigDecimal amount, Long ownerId) {
    }

    public static Line debit(LedgerAccount account, BigDecimal amount, Long ownerId) {
        return new Line(account, Direction.DEBIT, amount, ownerId);
    }

    public static Line credit(LedgerAccount account, BigDecimal amount, Long ownerId) {
        return new Line(account, Direction.CREDIT, amount, ownerId);
    }

    /** Enregistre une operation equilibree. Les lignes a 0 sont ignorees. */
    public void record(Long paymentId, String operation, List<Line> lines) {
        BigDecimal debits = sum(lines, Direction.DEBIT);
        BigDecimal credits = sum(lines, Direction.CREDIT);
        if (debits.compareTo(credits) != 0) {
            throw new IllegalStateException("Ecriture desequilibree : debits=" + debits + " credits=" + credits);
        }

        String ref = operation + "-" + paymentId + "-" + UUID.randomUUID().toString().substring(0, 8);
        for (Line line : lines) {
            if (line.amount().signum() == 0) {
                continue;
            }
            LedgerEntry entry = new LedgerEntry();
            entry.setTransactionRef(ref);
            entry.setPaymentId(paymentId);
            entry.setAccount(line.account());
            entry.setDirection(line.direction());
            entry.setAmount(line.amount());
            entry.setOwnerId(line.ownerId());
            repository.save(entry);
        }
    }

    /** Verifie que tout le journal est equilibre. */
    public LedgerCheckResponse check() {
        BigDecimal debits = repository.sumByDirection(Direction.DEBIT);
        BigDecimal credits = repository.sumByDirection(Direction.CREDIT);
        return new LedgerCheckResponse(debits, credits, debits.compareTo(credits) == 0);
    }

    private static BigDecimal sum(List<Line> lines, Direction direction) {
        return lines.stream()
                .filter(l -> l.direction() == direction)
                .map(Line::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
