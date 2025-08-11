package com.stripe.interview.model.entity.paymentprocessor;

import java.math.BigDecimal;
import java.time.Instant;

public class Refund extends Transaction {
    public String getOriginalChargeId() {
        return originalChargeId;
    }

    public void setOriginalChargeId(String originalChargeId) {
        this.originalChargeId = originalChargeId;
    }

    private String originalChargeId;   // must refer to a prior Charge

    public Refund(String transactionId, String idempotencyKey, BigDecimal amount, String currency, Instant createdAt, String originalChargeId) {
        super(transactionId, idempotencyKey, amount, currency, createdAt);
        this.originalChargeId = originalChargeId;
    }
}
