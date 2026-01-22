package com.hiberus.bank.hiberus_banking.application.port.out;

import com.hiberus.bank.hiberus_banking.domain.model.PaymentOrder;
import com.hiberus.bank.hiberus_banking.domain.model.PaymentOrderId;

import reactor.core.publisher.Mono;

public interface PaymentOrderRepositoryPort {
    Mono<PaymentOrder> save(PaymentOrder order);

    Mono<PaymentOrder> findById(PaymentOrderId id);    
}
