package com.hiberus.bank.hiberus_banking.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Currency;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.hiberus.bank.hiberus_banking.application.dto.InitiatePaymentOrderCommand;
import com.hiberus.bank.hiberus_banking.application.dto.PaymentOrderView;
import com.hiberus.bank.hiberus_banking.application.port.out.PaymentOrderRepositoryPort;
import com.hiberus.bank.hiberus_banking.application.service.InitiatePaymentOrderService.PaymentBusinessIdGenerator;
import com.hiberus.bank.hiberus_banking.domain.model.Iban;
import com.hiberus.bank.hiberus_banking.domain.model.Money;
import com.hiberus.bank.hiberus_banking.domain.model.PaymentOrder;

import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class InitiatePaymentOrderServiceTest {

    @Mock
    private PaymentOrderRepositoryPort repo;

    @Mock
    private PaymentBusinessIdGenerator businessIdGenerator;

    private Clock clock;
    private InitiatePaymentOrderService service;
    private Instant fixedInstant;

    @BeforeEach
    void setUp() {
        fixedInstant = Instant.parse("2026-01-22T10:00:00Z");
        clock = Clock.fixed(fixedInstant, ZoneId.of("UTC"));
        service = new InitiatePaymentOrderService(repo, businessIdGenerator, clock);
    }

    @Test
    void initiate_shouldCreateAndSavePaymentOrder() {
        // Given
        InitiatePaymentOrderCommand command = new InitiatePaymentOrderCommand(
                "EXT-REF-001",
                "ES1234567890123456789012",
                "FR9876543210987654321098",
                new BigDecimal("100.50"),
                "EUR",
                "Payment for invoice",
                LocalDate.parse("2026-02-01")
        );

        String generatedId = "PO-0001";
        when(businessIdGenerator.nextBusinessId()).thenReturn(generatedId);

        PaymentOrder savedOrder = PaymentOrder.createAccepted(
                generatedId,
                "EXT-REF-001",
                new Iban(command.debtorIban()),
                new Iban(command.creditorIban()),
                new Money(new BigDecimal(command.amount().toString()), Currency.getInstance("EUR")),
                command.remittanceInfo(),
                command.requestedExecutionDate(),
                fixedInstant
        );
        when(repo.save(any(PaymentOrder.class))).thenReturn(Mono.just(savedOrder));

        // When
        Mono<PaymentOrderView> result = service.initiate(command);

        // Then
        StepVerifier.create(result)
                .assertNext(view -> {
                    assertThat(view.id()).isEqualTo(generatedId);
                    assertThat(view.externalReference()).isEqualTo("EXT-REF-001");
                    assertThat(view.debtorIban()).isEqualTo("ES1234567890123456789012");
                    assertThat(view.creditorIban()).isEqualTo("FR9876543210987654321098");
                    assertThat(view.amount()).isEqualByComparingTo(new BigDecimal("100.50"));
                    assertThat(view.currency()).isEqualTo("EUR");
                    assertThat(view.remittanceInfo()).isEqualTo("Payment for invoice");
                    assertThat(view.requestedExecutionDate()).isEqualTo(LocalDate.parse("2026-02-01"));
                    assertThat(view.status()).isEqualTo("ACCEPTED");
                    assertThat(view.createdAt()).isEqualTo(fixedInstant);
                })
                .verifyComplete();

        verify(businessIdGenerator).nextBusinessId();
        verify(repo).save(any(PaymentOrder.class));
    }

    @Test
    void initiate_shouldFailForInvalidCurrency() {
        // Given
        InitiatePaymentOrderCommand command = new InitiatePaymentOrderCommand(
                "EXT-REF-002",
                "ES1234567890123456789012",
                "FR9876543210987654321098",
                new BigDecimal("100.50"),
                "INVALID",
                "Payment",
                LocalDate.parse("2026-02-01")
        );

        // When
        Mono<PaymentOrderView> result = service.initiate(command);

        // Then
        StepVerifier.create(result)
                .expectErrorMatches(throwable -> 
                    throwable instanceof IllegalArgumentException &&
                    throwable.getMessage().contains("Invalid currency code: INVALID"))
                .verify();
    }

    @Test
    void initiate_shouldUseClock() {
        // Given
        InitiatePaymentOrderCommand command = new InitiatePaymentOrderCommand(
                "EXT-REF-003",
                "ES1234567890123456789012",
                "FR9876543210987654321098",
                new BigDecimal("50.00"),
                "USD",
                null,
                LocalDate.parse("2026-02-15")
        );

        when(businessIdGenerator.nextBusinessId()).thenReturn("PO-0002");
        
        PaymentOrder savedOrder = PaymentOrder.createAccepted(
                "PO-0002",
                "EXT-REF-003",
                new Iban(command.debtorIban()),
                new Iban(command.creditorIban()),
                new Money(new BigDecimal(command.amount().toString()), Currency.getInstance("USD")),
                null,
                command.requestedExecutionDate(),
                fixedInstant
        );
        when(repo.save(any(PaymentOrder.class))).thenReturn(Mono.just(savedOrder));

        // When
        Mono<PaymentOrderView> result = service.initiate(command);

        // Then
        StepVerifier.create(result)
                .assertNext(view -> {
                    assertThat(view.createdAt()).isEqualTo(fixedInstant);
                    assertThat(view.lastUpdatedAt()).isEqualTo(fixedInstant);
                })
                .verifyComplete();
    }
}
