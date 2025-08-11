package com.stripe.interview.store;

import com.stripe.interview.model.PaymentProcessorException;
import com.stripe.interview.model.entity.paymentprocessor.Account;
import com.stripe.interview.model.entity.paymentprocessor.AccountTransactionDetails;
import com.stripe.interview.model.entity.paymentprocessor.Transaction;
import com.stripe.interview.model.entity.paymentprocessor.TransactionResult;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;

public class PaymentProcessorStore {

    private final HashMap<String, AccountTransactionDetails> accountMap;
    private final HashMap<String, HashMap<String, TransactionResult>> transactionResult;
    // user : idemp: result


    public PaymentProcessorStore() {
        this.accountMap = new HashMap<>();
        this.transactionResult = new HashMap<>();
    }

    public void registerAccount(Account account) {
        if (accountMap.containsKey(account.getAccountId())) {
            throw new PaymentProcessorException("Account Already registered");
        }
        accountMap.put(account.getAccountId(), new AccountTransactionDetails(account));
    }

    public BigDecimal getBalance(String accountId) {
        return fetchAccountDetails(accountId).getBalance();
    }

    public List<Transaction> getTransactions(String accountId) {
        return fetchAccountDetails(accountId).getAllTransactions();
    }

    public TransactionResult processTransaction(String accountId, Transaction txn) {
        HashMap<String, TransactionResult> allProcessedTxnByUser = transactionResult.getOrDefault(accountId, new HashMap<>());
        TransactionResult processedTransaction = allProcessedTxnByUser.get(txn.getIdempotencyKey());
        if (!Objects.isNull(processedTransaction)) {
            return processedTransaction;
        }

        AccountTransactionDetails currentAccount = fetchAccountDetails(accountId);
        if (!txn.getCurrency().equals(currentAccount.getCurrency())) {
            throw new PaymentProcessorException("Currency Mismatched");
        }

        currentAccount.addTransaction(txn);

        TransactionResult result = new TransactionResult(txn);
        allProcessedTxnByUser.put(txn.getIdempotencyKey(), result);
        transactionResult.put(accountId, allProcessedTxnByUser);
        return result;
    }


    private AccountTransactionDetails fetchAccountDetails(String accountId) {
        AccountTransactionDetails accountTransactionDetails = accountMap.get(accountId);
        if (Objects.isNull(accountTransactionDetails)) {
            throw new PaymentProcessorException("Account not registered with us");
        }
        return accountTransactionDetails;
    }
}
