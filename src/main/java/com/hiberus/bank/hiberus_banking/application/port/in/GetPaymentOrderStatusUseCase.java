package com.hiberus.bank.hiberus_banking.application.port.in;

import com.hiberus.bank.hiberus_banking.application.dto.PaymentOrderStatusView;

import reactor.core.publisher.Mono;

public interface GetPaymentOrderStatusUseCase {
    Mono<PaymentOrderStatusView> getStatus(String paymentOrderId);
}
