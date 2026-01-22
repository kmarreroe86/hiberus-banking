package com.hiberus.bank.hiberus_banking.application.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record PaymentOrderView(
    String id,
    String externalReference,
    String debtorIban,
    String creditorIban,
    BigDecimal amount,
    String currency,
    String remittanceInfo,
    LocalDate requestedExecutionDate,
    String status,
    Instant createdAt,
    Instant lastUpdatedAt
) {}
