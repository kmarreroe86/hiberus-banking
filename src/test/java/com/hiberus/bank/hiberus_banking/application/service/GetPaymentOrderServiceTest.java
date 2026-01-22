package com.hiberus.bank.hiberus_banking.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Currency;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.hiberus.bank.hiberus_banking.application.dto.PaymentOrderView;
import com.hiberus.bank.hiberus_banking.application.port.out.PaymentOrderRepositoryPort;
import com.hiberus.bank.hiberus_banking.domain.error.NotFoundException;
import com.hiberus.bank.hiberus_banking.domain.model.Iban;
import com.hiberus.bank.hiberus_banking.domain.model.Money;
import com.hiberus.bank.hiberus_banking.domain.model.PaymentOrder;
import com.hiberus.bank.hiberus_banking.domain.model.PaymentOrderId;
import com.hiberus.bank.hiberus_banking.domain.model.PaymentOrderStatus;

import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class GetPaymentOrderServiceTest {

    @Mock
    private PaymentOrderRepositoryPort repo;

    private GetPaymentOrderService service;

    @BeforeEach
    void setUp() {
        service = new GetPaymentOrderService(repo);
    }

    @Test
    void getById_shouldReturnPaymentOrder() {
        // Given
        String id = "PO-001";
        Instant now = Instant.now();
        PaymentOrder order = PaymentOrder.reconstitute(
                new PaymentOrderId(id),
                "EXT-REF-001",
                new Iban("ES1234567890123456789012"),
                new Iban("FR9876543210987654321098"),
                new Money(new BigDecimal("100.00"), Currency.getInstance("EUR")),
                "Payment for invoice",
                LocalDate.parse("2026-02-01"),
                PaymentOrderStatus.ACCEPTED,
                now,
                now
        );

        when(repo.findById(new PaymentOrderId(id))).thenReturn(Mono.just(order));

        // When
        Mono<PaymentOrderView> result = service.getById(id);

        // Then
        StepVerifier.create(result)
                .assertNext(view -> {
                    assertThat(view.id()).isEqualTo(id);
                    assertThat(view.externalReference()).isEqualTo("EXT-REF-001");
                    assertThat(view.debtorIban()).isEqualTo("ES1234567890123456789012");
                    assertThat(view.creditorIban()).isEqualTo("FR9876543210987654321098");
                    assertThat(view.amount()).isEqualByComparingTo(new BigDecimal("100.00"));
                    assertThat(view.currency()).isEqualTo("EUR");
                    assertThat(view.remittanceInfo()).isEqualTo("Payment for invoice");
                    assertThat(view.requestedExecutionDate()).isEqualTo(LocalDate.parse("2026-02-01"));
                    assertThat(view.status()).isEqualTo("ACCEPTED");
                    assertThat(view.createdAt()).isEqualTo(now);
                    assertThat(view.lastUpdatedAt()).isEqualTo(now);
                })
                .verifyComplete();

        verify(repo).findById(new PaymentOrderId(id));
    }

    @Test
    void getById_shouldThrowNotFoundExceptionWhenOrderDoesNotExist() {
        // Given
        String id = "PO-999";
        when(repo.findById(new PaymentOrderId(id))).thenReturn(Mono.empty());

        // When
        Mono<PaymentOrderView> result = service.getById(id);

        // Then
        StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                        throwable instanceof NotFoundException &&
                        throwable.getMessage().contains("Payment order not found: PO-999"))
                .verify();

        verify(repo).findById(new PaymentOrderId(id));
    }

    @Test
    void getById_shouldHandleSettledStatus() {
        // Given
        String id = "PO-002";
        Instant createdAt = Instant.parse("2026-01-15T10:00:00Z");
        Instant settledAt = Instant.parse("2026-01-20T15:00:00Z");
        PaymentOrder order = PaymentOrder.reconstitute(
                new PaymentOrderId(id),
                "EXT-REF-002",
                new Iban("ES1234567890123456789012"),
                new Iban("FR9876543210987654321098"),
                new Money(new BigDecimal("200.00"), Currency.getInstance("USD")),
                "Monthly payment",
                LocalDate.parse("2026-03-01"),
                PaymentOrderStatus.SETTLED,
                createdAt,
                settledAt
        );

        when(repo.findById(new PaymentOrderId(id))).thenReturn(Mono.just(order));

        // When
        Mono<PaymentOrderView> result = service.getById(id);

        // Then
        StepVerifier.create(result)
                .assertNext(view -> {
                    assertThat(view.status()).isEqualTo("SETTLED");
                    assertThat(view.createdAt()).isEqualTo(createdAt);
                    assertThat(view.lastUpdatedAt()).isEqualTo(settledAt);
                })
                .verifyComplete();
    }

    @Test
    void getById_shouldHandleNullRemittanceInfo() {
        // Given
        String id = "PO-003";
        Instant now = Instant.now();
        PaymentOrder order = PaymentOrder.reconstitute(
                new PaymentOrderId(id),
                "EXT-REF-003",
                new Iban("ES1234567890123456789012"),
                new Iban("FR9876543210987654321098"),
                new Money(new BigDecimal("50.00"), Currency.getInstance("EUR")),
                null,
                LocalDate.parse("2026-02-15"),
                PaymentOrderStatus.ACCEPTED,
                now,
                now
        );

        when(repo.findById(new PaymentOrderId(id))).thenReturn(Mono.just(order));

        // When
        Mono<PaymentOrderView> result = service.getById(id);

        // Then
        StepVerifier.create(result)
                .assertNext(view -> {
                    assertThat(view.remittanceInfo()).isNull();
                })
                .verifyComplete();
    }
}
