package com.hiberus.bank.hiberus_banking.adapter.out.persistence;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("payment_orders")
public class PaymentOrderEntity implements Persistable<String> {

    @Id
    @Column("id")
    private String id;

    @Transient
    private boolean isNew;

    @Column("external_reference")
    private String externalReference;

    @Column("debtor_iban")
    private String debtorIban;

    @Column("creditor_iban")
    private String creditorIban;

    @Column("amount")
    private BigDecimal amount;

    @Column("currency")
    private String currency;

    @Column("remittance_info")
    private String remittanceInfo;

    @Column("requested_execution_date")
    private LocalDate requestedExecutionDate;

    @Column("status")
    private String status;

    @Column("created_at")
    private Instant createdAt;

    @Column("last_updated_at")
    private Instant lastUpdatedAt;

    public PaymentOrderEntity() {
    }

    public PaymentOrderEntity(String id, String externalReference, String debtorIban, String creditorIban, BigDecimal amount,
            String currency, String remittanceInfo, LocalDate requestedExecutionDate, String status, Instant createdAt,
            Instant lastUpdatedAt) {
        this.id = id;
        this.externalReference = externalReference;
        this.debtorIban = debtorIban;
        this.creditorIban = creditorIban;
        this.amount = amount;
        this.currency = currency;
        this.remittanceInfo = remittanceInfo;
        this.requestedExecutionDate = requestedExecutionDate;
        this.status = status;
        this.createdAt = createdAt;
        this.lastUpdatedAt = lastUpdatedAt;
    }

    @Override
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    @Override
    public boolean isNew() {
        return isNew;
    }

    public PaymentOrderEntity markNew() {
        this.isNew = true;
        return this;
    }

    public String getExternalReference() {
        return externalReference;
    }

    public void setExternalReference(String externalReference) {
        this.externalReference = externalReference;
    }

    public String getDebtorIban() {
        return debtorIban;
    }

    public void setDebtorIban(String debtorIban) {
        this.debtorIban = debtorIban;
    }

    public String getCreditorIban() {
        return creditorIban;
    }

    public void setCreditorIban(String creditorIban) {
        this.creditorIban = creditorIban;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getRemittanceInfo() {
        return remittanceInfo;
    }

    public void setRemittanceInfo(String remittanceInfo) {
        this.remittanceInfo = remittanceInfo;
    }

    public LocalDate getRequestedExecutionDate() {
        return requestedExecutionDate;
    }

    public void setRequestedExecutionDate(LocalDate requestedExecutionDate) {
        this.requestedExecutionDate = requestedExecutionDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getLastUpdatedAt() {
        return lastUpdatedAt;
    }

    public void setLastUpdatedAt(Instant lastUpdatedAt) {
        this.lastUpdatedAt = lastUpdatedAt;
    }
}