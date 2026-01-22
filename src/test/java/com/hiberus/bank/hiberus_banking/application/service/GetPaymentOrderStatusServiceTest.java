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

import com.hiberus.bank.hiberus_banking.application.dto.PaymentOrderStatusView;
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
class GetPaymentOrderStatusServiceTest {

    @Mock
    private PaymentOrderRepositoryPort repo;

    private GetPaymentOrderStatusService service;

    @BeforeEach
    void setUp() {
        service = new GetPaymentOrderStatusService(repo);
    }

    @Test
    void getStatus_shouldReturnPaymentOrderStatus() {
        // Given
        String id = "PO-001";
        Instant now = Instant.now();
        PaymentOrder order = PaymentOrder.reconstitute(
                new PaymentOrderId(id),
                "EXT-REF-001",
                new Iban("ES1234567890123456789012"),
                new Iban("FR9876543210987654321098"),
                new Money(new BigDecimal("100.00"), Currency.getInstance("EUR")),
                "Payment",
                LocalDate.parse("2026-02-01"),
                PaymentOrderStatus.ACCEPTED,
                now,
                now
        );

        when(repo.findById(new PaymentOrderId(id))).thenReturn(Mono.just(order));

        // When
        Mono<PaymentOrderStatusView> result = service.getStatus(id);

        // Then
        StepVerifier.create(result)
                .assertNext(view -> {
                    assertThat(view.id()).isEqualTo(id);
                    assertThat(view.status()).isEqualTo("ACCEPTED");
                    assertThat(view.lastUpdatedAt()).isEqualTo(now);
                })
                .verifyComplete();

        verify(repo).findById(new PaymentOrderId(id));
    }

    @Test
    void getStatus_shouldThrowNotFoundExceptionWhenOrderDoesNotExist() {
        // Given
        String id = "PO-999";
        when(repo.findById(new PaymentOrderId(id))).thenReturn(Mono.empty());

        // When
        Mono<PaymentOrderStatusView> result = service.getStatus(id);

        // Then
        StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                        throwable instanceof NotFoundException &&
                        throwable.getMessage().contains("Payment order not found: PO-999"))
                .verify();

        verify(repo).findById(new PaymentOrderId(id));
    }

    @Test
    void getStatus_shouldReturnSettledStatus() {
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
                "Payment",
                LocalDate.parse("2026-03-01"),
                PaymentOrderStatus.SETTLED,
                createdAt,
                settledAt
        );

        when(repo.findById(new PaymentOrderId(id))).thenReturn(Mono.just(order));

        // When
        Mono<PaymentOrderStatusView> result = service.getStatus(id);

        // Then
        StepVerifier.create(result)
                .assertNext(view -> {
                    assertThat(view.id()).isEqualTo(id);
                    assertThat(view.status()).isEqualTo("SETTLED");
                    assertThat(view.lastUpdatedAt()).isEqualTo(settledAt);
                })
                .verifyComplete();
    }

    @Test
    void getStatus_shouldHandleDifferentTimestamps() {
        // Given
        String id = "PO-003";
        Instant createdAt = Instant.parse("2026-01-10T08:00:00Z");
        Instant lastUpdatedAt = Instant.parse("2026-01-18T14:30:00Z");
        PaymentOrder order = PaymentOrder.reconstitute(
                new PaymentOrderId(id),
                "EXT-REF-003",
                new Iban("ES1234567890123456789012"),
                new Iban("FR9876543210987654321098"),
                new Money(new BigDecimal("300.00"), Currency.getInstance("GBP")),
                "Payment",
                LocalDate.parse("2026-02-15"),
                PaymentOrderStatus.ACCEPTED,
                createdAt,
                lastUpdatedAt
        );

        when(repo.findById(new PaymentOrderId(id))).thenReturn(Mono.just(order));

        // When
        Mono<PaymentOrderStatusView> result = service.getStatus(id);

        // Then
        StepVerifier.create(result)
                .assertNext(view -> {
                    assertThat(view.lastUpdatedAt()).isEqualTo(lastUpdatedAt);
                    assertThat(view.lastUpdatedAt()).isNotEqualTo(createdAt);
                })
                .verifyComplete();
    }
}
