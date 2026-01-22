package com.hiberus.bank.hiberus_banking.adapter.out.persistence;

import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;

import reactor.core.publisher.Mono;

@Repository
public interface SpringDataPaymentOrderRepository extends R2dbcRepository<PaymentOrderEntity, String> {
    Mono<PaymentOrderEntity> findByExternalReference(String externalReference);
}
