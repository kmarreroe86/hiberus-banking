package com.hiberus.bank.hiberus_banking.application.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.hiberus.bank.hiberus_banking.application.dto.PaymentOrderView;
import com.hiberus.bank.hiberus_banking.application.port.in.GetPaymentOrderUseCase;
import com.hiberus.bank.hiberus_banking.application.port.out.PaymentOrderRepositoryPort;
import com.hiberus.bank.hiberus_banking.domain.error.NotFoundException;
import com.hiberus.bank.hiberus_banking.domain.model.PaymentOrderId;

import reactor.core.publisher.Mono;

public class GetPaymentOrderService implements GetPaymentOrderUseCase {

    private static final Logger log = LoggerFactory.getLogger(GetPaymentOrderService.class);

    private final PaymentOrderRepositoryPort repo;

    public GetPaymentOrderService(PaymentOrderRepositoryPort repo) {
        this.repo = repo;
    }

    @Override
    public Mono<PaymentOrderView> getById(String paymentOrderId) {    
        log.info("Fetching payment order by id={}", paymentOrderId);
        return repo.findById(new PaymentOrderId(paymentOrderId))
            .switchIfEmpty(Mono.error(new NotFoundException("Payment order not found: " + paymentOrderId)))
            .doOnNext(order -> log.debug("Payment order found id={}, externalReference={}",
                    order.id().value(), order.externalReference()))
            .map(order -> new PaymentOrderView(
                order.id().value(),
                order.externalReference(),
                order.debtorIban().value(),
                order.creditorIban().value(),
                order.money().amount(),
                order.money().currency().getCurrencyCode(),
                order.remittanceInfo(),
                order.requestedExecutionDate(),
                order.status().name(),
                order.createdAt(),
                order.lastUpdatedAt()
            ));
    }
}