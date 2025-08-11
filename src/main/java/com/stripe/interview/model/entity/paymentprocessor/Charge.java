package com.stripe.interview.model.entity.paymentprocessor;

import java.math.BigDecimal;
import java.time.Instant;

public class Charge  extends Transaction {

    public Charge(String transactionId, String idempotencyKey, BigDecimal amount, String currency, Instant createdAt) {
        super(transactionId, idempotencyKey, amount, currency, createdAt);
    }
}
