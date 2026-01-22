package com.hiberus.bank.hiberus_banking.application.dto;


import java.time.Instant;

public record PaymentOrderStatusView(
    String id,
    String status,
    Instant lastUpdatedAt
) {}
