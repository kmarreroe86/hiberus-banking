package com.hiberus.bank.hiberus_banking.domain.error;

public class ValidationException extends RuntimeException {
    public ValidationException(String message) {
        super(message);
    }
}
