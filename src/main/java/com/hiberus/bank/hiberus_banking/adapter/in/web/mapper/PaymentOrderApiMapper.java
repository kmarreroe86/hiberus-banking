package com.hiberus.bank.hiberus_banking.adapter.in.web.mapper;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import org.openapitools.jackson.nullable.JsonNullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.hiberus.bank.hiberus_banking.adapter.in.web.api.model.AccountReference;
import com.hiberus.bank.hiberus_banking.adapter.in.web.api.model.InstructedAmount;
import com.hiberus.bank.hiberus_banking.adapter.in.web.api.model.PaymentOrder;
import com.hiberus.bank.hiberus_banking.adapter.in.web.api.model.PaymentOrderInitiationRequest;
import com.hiberus.bank.hiberus_banking.adapter.in.web.api.model.PaymentOrderStatus;
import com.hiberus.bank.hiberus_banking.adapter.in.web.api.model.PaymentOrderStatusEnum;
import com.hiberus.bank.hiberus_banking.application.dto.InitiatePaymentOrderCommand;
import com.hiberus.bank.hiberus_banking.application.dto.PaymentOrderStatusView;
import com.hiberus.bank.hiberus_banking.application.dto.PaymentOrderView;

@Component
public class PaymentOrderApiMapper {

  private static final Logger log = LoggerFactory.getLogger(PaymentOrderApiMapper.class);

  public InitiatePaymentOrderCommand toCommand(PaymentOrderInitiationRequest req) {
    log.debug("Mapping initiation request externalReference={}", req.getExternalReference());
    return new InitiatePaymentOrderCommand(
        req.getExternalReference(),
        req.getDebtorAccount().getIban(),
        req.getCreditorAccount().getIban(),
        req.getInstructedAmount().getAmount(),
        req.getInstructedAmount().getCurrency(),
        req.getRemittanceInformation(),
        req.getRequestedExecutionDate()
    );
  }

  public PaymentOrder toApi(PaymentOrderView view) {
    log.debug("Mapping payment order view id={}, externalReference={}", view.id(), view.externalReference());
    var api = new PaymentOrder();
    api.setId(view.id());
    api.setExternalReference(view.externalReference());
        
    api.setDebtorAccount(new AccountReference().iban(view.debtorIban()));
    api.setCreditorAccount(new AccountReference().iban(view.creditorIban()));
    
    api.setInstructedAmount(new InstructedAmount()
        .amount(view.amount())
        .currency(view.currency()));
        
    api.setRemittanceInformation(toNullable(view.remittanceInfo()));
    api.setRequestedExecutionDate(view.requestedExecutionDate());
    api.setStatus(PaymentOrderStatusEnum.fromValue(view.status()));
    api.setCreatedAt(toNullable(toOffsetDateTime(view.createdAt())));
    api.setLastUpdatedAt(toNullable(toOffsetDateTime(view.lastUpdatedAt())));
    return api;
  }

  public PaymentOrderStatus toApiStatus(PaymentOrderStatusView view) {
    log.debug("Mapping payment order status id={}, status={}", view.id(), view.status());
    var api = new PaymentOrderStatus();
    api.setId(view.id());
    api.setStatus(PaymentOrderStatusEnum.fromValue(view.status()));
    api.setLastUpdatedAt(toNullable(toOffsetDateTime(view.lastUpdatedAt())));
    return api;
  }

  private static OffsetDateTime toOffsetDateTime(java.time.Instant instant) {
    return instant == null ? null : instant.atOffset(ZoneOffset.UTC);
  }

  private static <T> JsonNullable<T> toNullable(T value) {
    return value == null ? JsonNullable.undefined() : JsonNullable.of(value);
  }
}