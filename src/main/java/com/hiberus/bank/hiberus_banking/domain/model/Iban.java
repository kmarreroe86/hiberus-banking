package com.hiberus.bank.hiberus_banking.domain.model;

import com.hiberus.bank.hiberus_banking.domain.error.ValidationException;

public record Iban(String value) {
    public Iban {
        if (value == null || value.isBlank()) {
            throw new ValidationException("IBAN must not be blank");
        }
        if (value.length() < 5 || value.length() > 34) {
            throw new ValidationException("IBAN length must be between 5 and 34");
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
