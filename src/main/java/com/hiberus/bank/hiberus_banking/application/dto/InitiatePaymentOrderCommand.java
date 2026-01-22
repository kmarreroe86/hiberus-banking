package com.hiberus.bank.hiberus_banking.application.dto;

import java.time.LocalDate;

public record InitiatePaymentOrderCommand(
    String externalReference,
    String debtorIban,
    String creditorIban,
    Number amount,
    String currency,
    String remittanceInfo,
    LocalDate requestedExecutionDate
) {}
