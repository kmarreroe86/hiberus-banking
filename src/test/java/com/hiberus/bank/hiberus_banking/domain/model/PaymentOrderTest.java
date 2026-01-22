package com.hiberus.bank.hiberus_banking.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Currency;

import org.junit.jupiter.api.Test;

import com.hiberus.bank.hiberus_banking.domain.error.ValidationException;

class PaymentOrderTest {

    @Test
    void createAccepted_shouldCreatePaymentOrderWithAcceptedStatus() {
        // Given
        String id = "PO-001";
        String externalReference = "EXT-REF-001";
        Iban debtorIban = new Iban("ES1234567890123456789012");
        Iban creditorIban = new Iban("FR9876543210987654321098");
        Money money = new Money(new BigDecimal("100.00"), Currency.getInstance("EUR"));
        String remittanceInfo = "Payment for invoice";
        LocalDate requestedExecutionDate = LocalDate.parse("2026-02-01");
        Instant now = Instant.now();

        // When
        PaymentOrder order = PaymentOrder.createAccepted(
                id,
                externalReference,
                debtorIban,
                creditorIban,
                money,
                remittanceInfo,
                requestedExecutionDate,
                now
        );

        // Then
        assertThat(order.id().value()).isEqualTo(id);
        assertThat(order.externalReference()).isEqualTo(externalReference);
        assertThat(order.debtorIban()).isEqualTo(debtorIban);
        assertThat(order.creditorIban()).isEqualTo(creditorIban);
        assertThat(order.money()).isEqualTo(money);
        assertThat(order.remittanceInfo()).isEqualTo(remittanceInfo);
        assertThat(order.requestedExecutionDate()).isEqualTo(requestedExecutionDate);
        assertThat(order.status()).isEqualTo(PaymentOrderStatus.ACCEPTED);
        assertThat(order.createdAt()).isEqualTo(now);
        assertThat(order.lastUpdatedAt()).isEqualTo(now);
    }

    @Test
    void reconstitute_shouldRecreatePaymentOrder() {
        // Given
        PaymentOrderId id = new PaymentOrderId("PO-002");
        String externalReference = "EXT-REF-002";
        Iban debtorIban = new Iban("ES1234567890123456789012");
        Iban creditorIban = new Iban("FR9876543210987654321098");
        Money money = new Money(new BigDecimal("200.00"), Currency.getInstance("USD"));
        String remittanceInfo = "Monthly payment";
        LocalDate requestedExecutionDate = LocalDate.parse("2026-03-01");
        PaymentOrderStatus status = PaymentOrderStatus.SETTLED;
        Instant createdAt = Instant.parse("2026-01-15T10:00:00Z");
        Instant lastUpdatedAt = Instant.parse("2026-01-20T15:30:00Z");

        // When
        PaymentOrder order = PaymentOrder.reconstitute(
                id,
                externalReference,
                debtorIban,
                creditorIban,
                money,
                remittanceInfo,
                requestedExecutionDate,
                status,
                createdAt,
                lastUpdatedAt
        );

        // Then
        assertThat(order.id()).isEqualTo(id);
        assertThat(order.externalReference()).isEqualTo(externalReference);
        assertThat(order.status()).isEqualTo(PaymentOrderStatus.SETTLED);
        assertThat(order.createdAt()).isEqualTo(createdAt);
        assertThat(order.lastUpdatedAt()).isEqualTo(lastUpdatedAt);
    }

    @Test
    void createAccepted_shouldRejectSameDebtorAndCreditorIban() {
        // Given
        String sameIban = "ES1234567890123456789012";
        Iban debtorIban = new Iban(sameIban);
        Iban creditorIban = new Iban(sameIban);
        Money money = new Money(new BigDecimal("100.00"), Currency.getInstance("EUR"));
        Instant now = Instant.now();

        // When/Then
        assertThatThrownBy(() -> PaymentOrder.createAccepted(
                "PO-003",
                "EXT-REF-003",
                debtorIban,
                creditorIban,
                money,
                "Payment",
                LocalDate.parse("2026-02-01"),
                now
        ))
        .isInstanceOf(ValidationException.class)
        .hasMessageContaining("debtorIban and creditorIban must be different");
    }

    @Test
    void createAccepted_shouldRejectBlankExternalReference() {
        // Given
        Iban debtorIban = new Iban("ES1234567890123456789012");
        Iban creditorIban = new Iban("FR9876543210987654321098");
        Money money = new Money(new BigDecimal("100.00"), Currency.getInstance("EUR"));
        Instant now = Instant.now();

        // When/Then
        assertThatThrownBy(() -> PaymentOrder.createAccepted(
                "PO-004",
                "",
                debtorIban,
                creditorIban,
                money,
                "Payment",
                LocalDate.parse("2026-02-01"),
                now
        ))
        .isInstanceOf(ValidationException.class)
        .hasMessageContaining("externalReference must not be blank");
    }

    @Test
    void markSettled_shouldChangeStatusAndUpdateTimestamp() {
        // Given
        Instant createdAt = Instant.parse("2026-01-15T10:00:00Z");
        PaymentOrder order = PaymentOrder.createAccepted(
                "PO-005",
                "EXT-REF-005",
                new Iban("ES1234567890123456789012"),
                new Iban("FR9876543210987654321098"),
                new Money(new BigDecimal("150.00"), Currency.getInstance("EUR")),
                "Payment",
                LocalDate.parse("2026-02-01"),
                createdAt
        );

        Instant settledAt = Instant.parse("2026-01-20T15:00:00Z");

        // When
        order.markSettled(settledAt);

        // Then
        assertThat(order.status()).isEqualTo(PaymentOrderStatus.SETTLED);
        assertThat(order.lastUpdatedAt()).isEqualTo(settledAt);
        assertThat(order.createdAt()).isEqualTo(createdAt); // Should not change
    }

    @Test
    void reconstitute_shouldRejectNullId() {
        // When/Then
        assertThatThrownBy(() -> PaymentOrder.reconstitute(
                null,
                "EXT-REF-006",
                new Iban("ES1234567890123456789012"),
                new Iban("FR9876543210987654321098"),
                new Money(new BigDecimal("100.00"), Currency.getInstance("EUR")),
                "Payment",
                LocalDate.parse("2026-02-01"),
                PaymentOrderStatus.ACCEPTED,
                Instant.now(),
                Instant.now()
        ))
        .isInstanceOf(NullPointerException.class)
        .hasMessageContaining("id");
    }

    @Test
    void createAccepted_shouldAcceptNullRemittanceInfo() {
        // Given
        Instant now = Instant.now();

        // When
        PaymentOrder order = PaymentOrder.createAccepted(
                "PO-007",
                "EXT-REF-007",
                new Iban("ES1234567890123456789012"),
                new Iban("FR9876543210987654321098"),
                new Money(new BigDecimal("100.00"), Currency.getInstance("EUR")),
                null,
                LocalDate.parse("2026-02-01"),
                now
        );

        // Then
        assertThat(order.remittanceInfo()).isNull();
    }
}
