package com.hiberus.bank.hiberus_banking.application.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.hiberus.bank.hiberus_banking.application.dto.PaymentOrderStatusView;
import com.hiberus.bank.hiberus_banking.application.port.in.GetPaymentOrderStatusUseCase;
import com.hiberus.bank.hiberus_banking.application.port.out.PaymentOrderRepositoryPort;
import com.hiberus.bank.hiberus_banking.domain.error.NotFoundException;
import com.hiberus.bank.hiberus_banking.domain.model.PaymentOrderId;

import reactor.core.publisher.Mono;

public class GetPaymentOrderStatusService implements GetPaymentOrderStatusUseCase {

    private static final Logger log = LoggerFactory.getLogger(GetPaymentOrderStatusService.class);

    private final PaymentOrderRepositoryPort repo;

    public GetPaymentOrderStatusService(PaymentOrderRepositoryPort repo) {
        this.repo = repo;
    }

    @Override
    public Mono<PaymentOrderStatusView> getStatus(String paymentOrderId) {        
        log.info("Fetching payment order status by id={}", paymentOrderId);
        return repo.findById(new PaymentOrderId(paymentOrderId))
                .switchIfEmpty(Mono.error(new NotFoundException("Payment order not found: " + paymentOrderId)))
                .doOnNext(order -> log.debug("Payment order status found id={}, externalReference={}, status={}",
                        order.id().value(), order.externalReference(), order.status().name()))
                .map(order -> new PaymentOrderStatusView(
                        order.id().value(),
                        order.status().name(),
                        order.lastUpdatedAt()));
    }
}