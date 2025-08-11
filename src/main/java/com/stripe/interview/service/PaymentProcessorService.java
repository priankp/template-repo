package com.stripe.interview.service;

import com.stripe.interview.model.entity.paymentprocessor.Account;
import com.stripe.interview.model.entity.paymentprocessor.Transaction;
import com.stripe.interview.model.entity.paymentprocessor.TransactionResult;
import com.stripe.interview.store.PaymentProcessorStore;

import java.math.BigDecimal;
import java.util.List;

public class PaymentProcessorService {

    private PaymentProcessorStore paymentProcessorStore;

    public PaymentProcessorService(PaymentProcessorStore paymentProcessorStore) {
        this.paymentProcessorStore = paymentProcessorStore;
    }

    /** Register a new account. Throw on duplicate ID. */
    public void registerAccount(Account account) {
        paymentProcessorStore.registerAccount(account);
    }

    /**
     * Process a Charge or Refund. Enforce:
     *  - Idempotency: same idempotencyKey & account => return same result.
     *  - Balance checks:
     *      * Charge: merchant balance += amount; customer balance -= amount.
     *      * Refund: customer balance += amount; merchant balance -= amount.
     *  - Currency match: transaction.currency == both accounts’ currency.
     *  - Refund original-charge lookup & single refund per idempotencyKey.
     */
    public TransactionResult processTransaction(String accountId, Transaction txn) {
        return paymentProcessorStore.processTransaction(accountId, txn);
    }

    /** Get current balance for an account. */
    public BigDecimal getBalance(String accountId) {
        return paymentProcessorStore.getBalance(accountId);
    }

    /** Get chronological list of all processed transactions for an account. */
    public List<Transaction> getTransactionHistory(String accountId) {
        return paymentProcessorStore.getTransactions(accountId);
    }
}
