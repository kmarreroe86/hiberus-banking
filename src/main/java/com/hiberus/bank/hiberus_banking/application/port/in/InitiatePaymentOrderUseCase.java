package com.hiberus.bank.hiberus_banking.application.port.in;

import com.hiberus.bank.hiberus_banking.application.dto.InitiatePaymentOrderCommand;
import com.hiberus.bank.hiberus_banking.application.dto.PaymentOrderView;

import reactor.core.publisher.Mono;

public interface InitiatePaymentOrderUseCase {

    Mono<PaymentOrderView> initiate(InitiatePaymentOrderCommand command);
}
