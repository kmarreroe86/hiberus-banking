package com.hiberus.bank.hiberus_banking.domain.model;

import com.hiberus.bank.hiberus_banking.domain.error.ValidationException;

public record PaymentOrderId(String value) {
    public PaymentOrderId {
        if (value == null || value.isBlank()) {
            throw new ValidationException("PaymentOrderId must not be blank");
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
