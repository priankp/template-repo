package com.stripe.interview;

import com.stripe.interview.model.entity.paymentprocessor.Account;
import com.stripe.interview.model.entity.paymentprocessor.Charge;
import com.stripe.interview.model.entity.paymentprocessor.Refund;
import com.stripe.interview.model.enums.AccountType;
import com.stripe.interview.service.PaymentProcessorService;
import com.stripe.interview.store.PaymentProcessorStore;
import org.junit.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.junit.Assert.assertEquals;

public class PaymentProcessorTest {

    PaymentProcessorService processorService = new PaymentProcessorService(new PaymentProcessorStore());

    @Test
    public void submitAccount() {
        Account merchantAccount = createBaseAccount(AccountType.MERCHANT);
        Account customerAccount = createBaseAccount(AccountType.CUSTOMER);

        processorService.registerAccount(customerAccount);
        processorService.registerAccount(merchantAccount);

        assertEquals(processorService.getBalance(merchantAccount.getAccountId()).floatValue(), 0f, 0.00);
        assertEquals(processorService.getBalance(customerAccount.getAccountId()).floatValue(), 0f, 0.00);
    }

    @Test
    public void submitWithTransactionAccount() {
        Account merchantAccount = createBaseAccount(AccountType.MERCHANT);
        Account customerAccount = createBaseAccount(AccountType.CUSTOMER);
        Charge chargeTransaction = createChargeTransaction();
        Refund refundTransaction = createRefundTransaction(chargeTransaction.getTransactionId());

        processorService.registerAccount(customerAccount);
        processorService.registerAccount(merchantAccount);
        processorService.processTransaction(merchantAccount.getAccountId(), chargeTransaction);
        processorService.processTransaction(customerAccount.getAccountId(), chargeTransaction);
        processorService.processTransaction(merchantAccount.getAccountId(), refundTransaction);
        processorService.processTransaction(customerAccount.getAccountId(), refundTransaction);

        assertEquals(processorService.getBalance(merchantAccount.getAccountId()).floatValue(), 0f, 0.00);
        assertEquals(processorService.getBalance(customerAccount.getAccountId()).floatValue(), 0f, 0.00);
        assertEquals(processorService.getTransactionHistory(customerAccount.getAccountId()).size(), 2);
        assertEquals(processorService.getTransactionHistory(merchantAccount.getAccountId()).size(), 2);
    }

    @Test
    public void submitWithTransactionAccountWithNonZeroBalance() {
        Account merchantAccount = createBaseAccount(AccountType.MERCHANT);
        Account customerAccount = createBaseAccount(AccountType.CUSTOMER);
        Charge chargeTransaction = createChargeTransaction();

        processorService.registerAccount(customerAccount);
        processorService.registerAccount(merchantAccount);
        processorService.processTransaction(merchantAccount.getAccountId(), chargeTransaction);
        processorService.processTransaction(customerAccount.getAccountId(), chargeTransaction);

        assertEquals(processorService.getBalance(merchantAccount.getAccountId()).floatValue(), 20f, 0.00);
        assertEquals(processorService.getBalance(customerAccount.getAccountId()).floatValue(), -20f, 0.00);
        assertEquals(processorService.getTransactionHistory(customerAccount.getAccountId()).size(), 1);
        assertEquals(processorService.getTransactionHistory(merchantAccount.getAccountId()).size(), 1);
    }

    @Test
    public void submitWithTransactionAccountWithNonZeroBalance_handleIdempotency() {
        Account merchantAccount = createBaseAccount(AccountType.MERCHANT);
        Account customerAccount = createBaseAccount(AccountType.CUSTOMER);
        Charge chargeTransaction = createChargeTransaction();

        processorService.registerAccount(customerAccount);
        processorService.registerAccount(merchantAccount);
        processorService.processTransaction(merchantAccount.getAccountId(), chargeTransaction);
        processorService.processTransaction(merchantAccount.getAccountId(), chargeTransaction);
        processorService.processTransaction(customerAccount.getAccountId(), chargeTransaction);
        processorService.processTransaction(customerAccount.getAccountId(), chargeTransaction);

        assertEquals(processorService.getBalance(merchantAccount.getAccountId()).floatValue(), 20f, 0.00);
        assertEquals(processorService.getBalance(customerAccount.getAccountId()).floatValue(), -20f, 0.00);
        assertEquals(processorService.getTransactionHistory(customerAccount.getAccountId()).size(), 1);
        assertEquals(processorService.getTransactionHistory(merchantAccount.getAccountId()).size(), 1);
    }

    private Charge createChargeTransaction() {
        return new Charge(
                UUID.randomUUID().toString(),
                UUID.randomUUID().toString(),
                new BigDecimal(20),
                "INR",
                Instant.now()
            );
    }

    private Refund createRefundTransaction(String originalId) {
        return new Refund(
                UUID.randomUUID().toString(),
                UUID.randomUUID().toString(),
                new BigDecimal(20),
                "INR",
                Instant.now(),
                originalId
        );
    }

    private Account createBaseAccount(AccountType type) {
        return new Account(
                UUID.randomUUID().toString(),
                type,
                new BigDecimal(0),
                "INR"
        );
    }
}
