package com.hiberus.bank.hiberus_banking.domain.model;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;

import com.hiberus.bank.hiberus_banking.domain.error.ValidationException;

public final class PaymentOrder {

    private final PaymentOrderId id;
    private final String externalReference;
    private final Iban debtorIban;
    private final Iban creditorIban;
    private final Money money;
    private final String remittanceInfo;
    private final LocalDate requestedExecutionDate;

    private PaymentOrderStatus status;
    private final Instant createdAt;
    private Instant lastUpdatedAt;

    private PaymentOrder(
            PaymentOrderId id,
            String externalReference,
            Iban debtorIban,
            Iban creditorIban,
            Money money,
            String remittanceInfo,
            LocalDate requestedExecutionDate,
            PaymentOrderStatus status,
            Instant createdAt,
            Instant lastUpdatedAt) {
        this.id = id;
        this.externalReference = requireNonBlank(externalReference, "externalReference");
        this.debtorIban = Objects.requireNonNull(debtorIban);
        this.creditorIban = Objects.requireNonNull(creditorIban);
        this.money = Objects.requireNonNull(money);
        this.remittanceInfo = remittanceInfo;
        this.requestedExecutionDate = Objects.requireNonNull(requestedExecutionDate);
        this.status = Objects.requireNonNull(status);
        this.createdAt = Objects.requireNonNull(createdAt);
        this.lastUpdatedAt = Objects.requireNonNull(lastUpdatedAt);
        
        if (this.debtorIban.value().equalsIgnoreCase(this.creditorIban.value())) {
            throw new ValidationException("debtorIban and creditorIban must be different");
        }
    }
    
    // For persistence support
    public static PaymentOrder reconstitute(
            PaymentOrderId id,
            String externalReference,
            Iban debtorIban,
            Iban creditorIban,
            Money money,
            String remittanceInfo,
            LocalDate requestedExecutionDate,
            PaymentOrderStatus status,
            Instant createdAt,
            Instant lastUpdatedAt) {
        Objects.requireNonNull(id, "id");
        return new PaymentOrder(id, externalReference, debtorIban, creditorIban, money, remittanceInfo,
                requestedExecutionDate, status, createdAt, lastUpdatedAt);
    }

    public static PaymentOrder createAccepted(
            String id,
            String externalReference,
            Iban debtorIban,
            Iban creditorIban,
            Money money,
            String remittanceInfo,
            LocalDate requestedExecutionDate,
            Instant now) {
        return new PaymentOrder(
                new PaymentOrderId(id),
                externalReference,
                debtorIban,
                creditorIban,
                money,
                remittanceInfo,
                requestedExecutionDate,
                PaymentOrderStatus.ACCEPTED,
                now,
                now);
    }

    public PaymentOrderId id() {
        return id;
    }

    public String externalReference() {
        return externalReference;
    }

    public Iban debtorIban() {
        return debtorIban;
    }

    public Iban creditorIban() {
        return creditorIban;
    }

    public Money money() {
        return money;
    }

    public String remittanceInfo() {
        return remittanceInfo;
    }

    public LocalDate requestedExecutionDate() {
        return requestedExecutionDate;
    }

    public PaymentOrderStatus status() {
        return status;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant lastUpdatedAt() {
        return lastUpdatedAt;
    }

    public void markSettled(Instant now) {
        this.status = PaymentOrderStatus.SETTLED;
        this.lastUpdatedAt = now;
    }

    private static String requireNonBlank(String value, String field) {
        if (value == null || value.isBlank())
            throw new ValidationException(field + " must not be blank");
        return value;
    }
}