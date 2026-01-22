package com.hiberus.bank.hiberus_banking.adapter.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Currency;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.hiberus.bank.hiberus_banking.domain.model.Iban;
import com.hiberus.bank.hiberus_banking.domain.model.Money;
import com.hiberus.bank.hiberus_banking.domain.model.PaymentOrder;
import com.hiberus.bank.hiberus_banking.domain.model.PaymentOrderId;
import com.hiberus.bank.hiberus_banking.domain.model.PaymentOrderStatus;

import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class PaymentOrderPersistenceAdapterTest {

    @Mock
    private SpringDataPaymentOrderRepository repository;

    private PaymentOrderPersistenceAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new PaymentOrderPersistenceAdapter(repository);
    }

    @Test
    void save_shouldPersistPaymentOrderAndReturnDomain() {
        // Given
        Instant now = Instant.now();
        PaymentOrder order = PaymentOrder.createAccepted(
                "PO-001",
                "EXT-REF-001",
                new Iban("ES1234567890123456789012"),
                new Iban("FR9876543210987654321098"),
                new Money(new BigDecimal("100.00"), Currency.getInstance("EUR")),
                "Payment for invoice",
                LocalDate.parse("2026-02-01"),
                now
        );

        PaymentOrderEntity savedEntity = new PaymentOrderEntity(
                "PO-001",
                "EXT-REF-001",
                "ES1234567890123456789012",
                "FR9876543210987654321098",
                new BigDecimal("100.00"),
                "EUR",
                "Payment for invoice",
                LocalDate.parse("2026-02-01"),
                "ACCEPTED",
                now,
                now
        );

        when(repository.save(any(PaymentOrderEntity.class))).thenReturn(Mono.just(savedEntity));

        // When
        Mono<PaymentOrder> result = adapter.save(order);

        // Then
        StepVerifier.create(result)
                .assertNext(savedOrder -> {
                    assertThat(savedOrder.id().value()).isEqualTo("PO-001");
                    assertThat(savedOrder.externalReference()).isEqualTo("EXT-REF-001");
                    assertThat(savedOrder.debtorIban().value()).isEqualTo("ES1234567890123456789012");
                    assertThat(savedOrder.creditorIban().value()).isEqualTo("FR9876543210987654321098");
                    assertThat(savedOrder.money().amount()).isEqualByComparingTo(new BigDecimal("100.00"));
                    assertThat(savedOrder.money().currency().getCurrencyCode()).isEqualTo("EUR");
                    assertThat(savedOrder.status()).isEqualTo(PaymentOrderStatus.ACCEPTED);
                })
                .verifyComplete();

        ArgumentCaptor<PaymentOrderEntity> entityCaptor = ArgumentCaptor.forClass(PaymentOrderEntity.class);
        verify(repository).save(entityCaptor.capture());
        assertThat(entityCaptor.getValue().isNew()).isTrue();
    }

    @Test
    void findById_shouldReturnPaymentOrder() {
        // Given
        String id = "PO-002";
        Instant now = Instant.now();
        PaymentOrderEntity entity = new PaymentOrderEntity(
                id,
                "EXT-REF-002",
                "ES1234567890123456789012",
                "FR9876543210987654321098",
                new BigDecimal("200.00"),
                "USD",
                "Monthly payment",
                LocalDate.parse("2026-03-01"),
                "SETTLED",
                now,
                now
        );

        when(repository.findById(id)).thenReturn(Mono.just(entity));

        // When
        Mono<PaymentOrder> result = adapter.findById(new PaymentOrderId(id));

        // Then
        StepVerifier.create(result)
                .assertNext(order -> {
                    assertThat(order.id().value()).isEqualTo(id);
                    assertThat(order.externalReference()).isEqualTo("EXT-REF-002");
                    assertThat(order.debtorIban().value()).isEqualTo("ES1234567890123456789012");
                    assertThat(order.creditorIban().value()).isEqualTo("FR9876543210987654321098");
                    assertThat(order.money().amount()).isEqualByComparingTo(new BigDecimal("200.00"));
                    assertThat(order.money().currency().getCurrencyCode()).isEqualTo("USD");
                    assertThat(order.remittanceInfo()).isEqualTo("Monthly payment");
                    assertThat(order.requestedExecutionDate()).isEqualTo(LocalDate.parse("2026-03-01"));
                    assertThat(order.status()).isEqualTo(PaymentOrderStatus.SETTLED);
                })
                .verifyComplete();

        verify(repository).findById(id);
    }

    @Test
    void findById_shouldReturnEmptyWhenNotFound() {
        // Given
        String id = "PO-999";
        when(repository.findById(id)).thenReturn(Mono.empty());

        // When
        Mono<PaymentOrder> result = adapter.findById(new PaymentOrderId(id));

        // Then
        StepVerifier.create(result)
                .verifyComplete();
    }

    @Test
    void save_shouldHandleNullRemittanceInfo() {
        // Given
        Instant now = Instant.now();
        PaymentOrder order = PaymentOrder.createAccepted(
                "PO-003",
                "EXT-REF-003",
                new Iban("ES1234567890123456789012"),
                new Iban("FR9876543210987654321098"),
                new Money(new BigDecimal("50.00"), Currency.getInstance("EUR")),
                null,
                LocalDate.parse("2026-02-01"),
                now
        );

        PaymentOrderEntity savedEntity = new PaymentOrderEntity(
                "PO-003",
                "EXT-REF-003",
                "ES1234567890123456789012",
                "FR9876543210987654321098",
                new BigDecimal("50.00"),
                "EUR",
                null,
                LocalDate.parse("2026-02-01"),
                "ACCEPTED",
                now,
                now
        );

        when(repository.save(any(PaymentOrderEntity.class))).thenReturn(Mono.just(savedEntity));

        // When
        Mono<PaymentOrder> result = adapter.save(order);

        // Then
        StepVerifier.create(result)
                .assertNext(savedOrder -> {
                    assertThat(savedOrder.remittanceInfo()).isNull();
                })
                .verifyComplete();
    }
}
