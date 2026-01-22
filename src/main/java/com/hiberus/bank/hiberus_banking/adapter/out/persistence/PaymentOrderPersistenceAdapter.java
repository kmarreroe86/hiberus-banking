package com.hiberus.bank.hiberus_banking.adapter.out.persistence;

import java.util.Currency;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.hiberus.bank.hiberus_banking.application.port.out.PaymentOrderRepositoryPort;
import com.hiberus.bank.hiberus_banking.domain.model.Iban;
import com.hiberus.bank.hiberus_banking.domain.model.Money;
import com.hiberus.bank.hiberus_banking.domain.model.PaymentOrder;
import com.hiberus.bank.hiberus_banking.domain.model.PaymentOrderId;
import com.hiberus.bank.hiberus_banking.domain.model.PaymentOrderStatus;

import reactor.core.publisher.Mono;

@Component
public class PaymentOrderPersistenceAdapter implements PaymentOrderRepositoryPort {

    private static final Logger log = LoggerFactory.getLogger(PaymentOrderPersistenceAdapter.class);

    private final SpringDataPaymentOrderRepository repository;

    public PaymentOrderPersistenceAdapter(SpringDataPaymentOrderRepository repository) {
        this.repository = repository;
    }

    @Override
    public Mono<PaymentOrder> save(PaymentOrder order) {
        String id = order.id() != null ? order.id().value() : null;
        log.debug("Persisting payment order id={}, externalReference={}", id, order.externalReference());
        PaymentOrderEntity entity = toEntity(order).markNew();
        return repository.save(entity)
                .map(this::toDomain);
    }

    @Override
    public Mono<PaymentOrder> findById(PaymentOrderId id) {
        log.debug("Loading payment order by id={}", id.value());
        return repository.findById(id.value())
                .map(this::toDomain);
    }

    private PaymentOrderEntity toEntity(PaymentOrder domain) {        
        return new PaymentOrderEntity(
                domain.id().value(),
                domain.externalReference(),
                domain.debtorIban().value(),
                domain.creditorIban().value(),
                domain.money().amount(),
                domain.money().currency().getCurrencyCode(),
                domain.remittanceInfo(),
                domain.requestedExecutionDate(),
                domain.status().name(),
                domain.createdAt(),
                domain.lastUpdatedAt()
        );
    }

    private PaymentOrder toDomain(PaymentOrderEntity entity) {
        return PaymentOrder.reconstitute(
                new PaymentOrderId(entity.getId()),
                entity.getExternalReference(),
                new Iban(entity.getDebtorIban()),
                new Iban(entity.getCreditorIban()),
                new Money(entity.getAmount(), Currency.getInstance(entity.getCurrency())),
                entity.getRemittanceInfo(),
                entity.getRequestedExecutionDate(),
                PaymentOrderStatus.valueOf(entity.getStatus()),
                entity.getCreatedAt(),
                entity.getLastUpdatedAt()
        );
    }
}