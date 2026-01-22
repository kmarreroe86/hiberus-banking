package com.hiberus.bank.hiberus_banking.adapter.in.web;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;

import com.hiberus.bank.hiberus_banking.adapter.in.web.api.PaymentOrdersApi;
import com.hiberus.bank.hiberus_banking.adapter.in.web.api.model.PaymentOrder;
import com.hiberus.bank.hiberus_banking.adapter.in.web.api.model.PaymentOrderInitiationRequest;
import com.hiberus.bank.hiberus_banking.adapter.in.web.api.model.PaymentOrderStatus;
import com.hiberus.bank.hiberus_banking.adapter.in.web.mapper.PaymentOrderApiMapper;
import com.hiberus.bank.hiberus_banking.application.port.in.GetPaymentOrderStatusUseCase;
import com.hiberus.bank.hiberus_banking.application.port.in.GetPaymentOrderUseCase;
import com.hiberus.bank.hiberus_banking.application.port.in.InitiatePaymentOrderUseCase;

import reactor.core.publisher.Mono;

@RestController
public class PaymentOrdersController implements PaymentOrdersApi {

    private static final Logger log = LoggerFactory.getLogger(PaymentOrdersController.class);

    private final InitiatePaymentOrderUseCase initiateUseCase;
    private final GetPaymentOrderUseCase getUseCase;
    private final GetPaymentOrderStatusUseCase statusUseCase;
    private final PaymentOrderApiMapper mapper;

    public PaymentOrdersController(
            InitiatePaymentOrderUseCase initiateUseCase,
            GetPaymentOrderUseCase getUseCase,
            GetPaymentOrderStatusUseCase statusUseCase,
            PaymentOrderApiMapper mapper) {
        this.initiateUseCase = initiateUseCase;
        this.getUseCase = getUseCase;
        this.statusUseCase = statusUseCase;
        this.mapper = mapper;
    }

    @Override
    public Mono<ResponseEntity<PaymentOrder>> initiatePaymentOrder(Mono<PaymentOrderInitiationRequest> request,
            ServerWebExchange exchange) {
        log.info("Received payment order initiation request");
        return request
                .map(mapper::toCommand)
                .flatMap(initiateUseCase::initiate)
                .map(mapper::toApi)
                .map(response -> ResponseEntity.status(201).body(response))
                .doOnSuccess(resp -> {
                    String id = resp != null && resp.getBody() != null ? resp.getBody().getId() : null;
                    log.info("Initiate payment order completed status={}, id={}",
                            resp != null ? resp.getStatusCode() : null, id);
                });
    }

    @Override
    public Mono<ResponseEntity<PaymentOrder>> getPaymentOrder(String paymentOrderId, ServerWebExchange exchange) {
        log.info("Received get payment order request id={}", paymentOrderId);
        return getUseCase.getById(paymentOrderId)
                .map(mapper::toApi)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build())
                .doOnSuccess(resp -> log.info("Get payment order completed status={}, id={}",
                        resp != null ? resp.getStatusCode() : null, paymentOrderId));
    }

    @Override
    public Mono<ResponseEntity<PaymentOrderStatus>> getPaymentOrderStatus(String paymentOrderId,
            ServerWebExchange exchange) {
        log.info("Received get payment order status request id={}", paymentOrderId);
        return statusUseCase.getStatus(paymentOrderId)
                .map(mapper::toApiStatus)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build())
                .doOnSuccess(resp -> log.info("Get payment order status completed status={}, id={}",
                        resp != null ? resp.getStatusCode() : null, paymentOrderId));
    }

}