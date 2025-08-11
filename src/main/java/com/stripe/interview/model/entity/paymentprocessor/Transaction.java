package com.stripe.interview.model.entity.paymentprocessor;

import java.math.BigDecimal;
import java.time.Instant;

public abstract class Transaction {
    private String transactionId;      // unique
    private String idempotencyKey;     // non-null
    private BigDecimal amount;         // positive
    private String currency;           // matches account
    private Instant createdAt;

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public void setIdempotencyKey(String idempotencyKey) {
        this.idempotencyKey = idempotencyKey;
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

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    protected Transaction(String transactionId, String idempotencyKey, BigDecimal amount, String currency, Instant createdAt) {
        this.transactionId = transactionId;
        this.idempotencyKey = idempotencyKey;
        this.amount = amount;
        this.currency = currency;
        this.createdAt = createdAt;
    }
}
