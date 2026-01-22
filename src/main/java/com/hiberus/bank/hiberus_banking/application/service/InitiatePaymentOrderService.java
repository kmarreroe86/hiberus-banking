package com.hiberus.bank.hiberus_banking.application.service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.Currency;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.hiberus.bank.hiberus_banking.application.dto.InitiatePaymentOrderCommand;
import com.hiberus.bank.hiberus_banking.application.dto.PaymentOrderView;
import com.hiberus.bank.hiberus_banking.application.port.in.InitiatePaymentOrderUseCase;
import com.hiberus.bank.hiberus_banking.application.port.out.PaymentOrderRepositoryPort;
import com.hiberus.bank.hiberus_banking.domain.model.Iban;
import com.hiberus.bank.hiberus_banking.domain.model.Money;
import com.hiberus.bank.hiberus_banking.domain.model.PaymentOrder;

import reactor.core.publisher.Mono;

public class InitiatePaymentOrderService implements InitiatePaymentOrderUseCase {

    private static final Logger log = LoggerFactory.getLogger(InitiatePaymentOrderService.class);

    private final PaymentOrderRepositoryPort repo;
    private final PaymentBusinessIdGenerator businessIdGenerator;
    private final Clock clock;

    public InitiatePaymentOrderService(
            PaymentOrderRepositoryPort repo,
            PaymentBusinessIdGenerator businessIdGenerator,
            Clock clock) {
        this.repo = repo;
        this.businessIdGenerator = businessIdGenerator;
        this.clock = clock;
    }

    @Override
    public Mono<PaymentOrderView> initiate(InitiatePaymentOrderCommand command) {        
        return Mono.defer(() -> {
            log.info("Initiating payment order for clientReference={}", command.externalReference());
            final Currency currency;
            try {
                currency = Currency.getInstance(command.currency());
            } catch (IllegalArgumentException ex) {
                return Mono.error(new IllegalArgumentException(
                        "Invalid currency code: " + command.currency(), ex));
            }

            Instant now = clock.instant();
            PaymentOrder order = PaymentOrder.createAccepted(
                    businessIdGenerator.nextBusinessId(),
                    command.externalReference(),
                    new Iban(command.debtorIban()),
                    new Iban(command.creditorIban()),
                    new Money(new BigDecimal(command.amount().toString()), currency),
                    command.remittanceInfo(),
                    command.requestedExecutionDate(),
                    now);
            return repo.save(order)
                    .doOnNext(saved -> log.info("Payment order saved id={}, externalReference={}",
                            saved.id().value(), saved.externalReference()))
                    .map(InitiatePaymentOrderService::toView);
        });
    }

    private static PaymentOrderView toView(PaymentOrder o) {
        return new PaymentOrderView(
                o.id().value(),
                o.externalReference(),
                o.debtorIban().value(),
                o.creditorIban().value(),
                o.money().amount(),
                o.money().currency().getCurrencyCode(),
                o.remittanceInfo(),
                o.requestedExecutionDate(),
                o.status().name(),
                o.createdAt(),
                o.lastUpdatedAt());
    }

    public interface PaymentBusinessIdGenerator {
        String nextBusinessId();
    }

}