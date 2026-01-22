package com.hiberus.bank.hiberus_banking.domain.model;

import java.math.BigDecimal;
import java.util.Currency;

import com.hiberus.bank.hiberus_banking.domain.error.ValidationException;

public record Money(BigDecimal amount, Currency currency) {

    public Money {
        if (amount == null)
            throw new ValidationException("amount must not be null");
        if (currency == null)
            throw new ValidationException("currency must not be null");
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("amount must be greater than 0");
        }
    }

    public static Money of(Number amount, String currencyCode) {
        if (amount == null)
            throw new ValidationException("amount must not be null");
        if (currencyCode == null || currencyCode.isBlank())
            throw new ValidationException("currency must not be blank");

        Currency currency;
        try {
            currency = Currency.getInstance(currencyCode);
        } catch (IllegalArgumentException ex) {
            throw new ValidationException("currency must be a valid ISO 4217 code");
        }

        return new Money(new BigDecimal(amount.toString()), currency);
    }
}