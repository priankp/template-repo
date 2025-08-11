package com.stripe.interview.model.entity.paymentprocessor;

import com.stripe.interview.model.enums.AccountType;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class AccountTransactionDetails extends Account {

    private List<Transaction> allTransactions;

    public AccountTransactionDetails(String accountId, AccountType type, BigDecimal balance, String currency) {
        super(accountId, type, balance, currency);
        this.allTransactions = new ArrayList<>();
    }
    public AccountTransactionDetails(Account account) {
        super(account.getAccountId(), account.getType(), account.getBalance(), account.getCurrency());
        this.allTransactions = new ArrayList<>();
    }


    public List<Transaction> getAllTransactions() {
        return allTransactions;
    }

    public void setAllTransactions(List<Transaction> allTransactions) {
        this.allTransactions = allTransactions;
    }

    public AccountTransactionDetails(String accountId, AccountType type, BigDecimal balance, String currency, List<Transaction> allTransactions) {
        super(accountId, type, balance, currency);
        this.allTransactions = allTransactions;
    }

    public void addTransaction(Transaction txn) {
        if (txn instanceof Refund) {
            if (AccountType.CUSTOMER.name().equals(getType().name())) {
                setBalance(getBalance().add(txn.getAmount()));
            } else {
                setBalance(getBalance().subtract(txn.getAmount()));
            }
        } else {
            if (AccountType.MERCHANT.name().equals(getType().name())) {
                setBalance(getBalance().add(txn.getAmount()));
            } else {
                setBalance(getBalance().subtract(txn.getAmount()));
            }
        }
        allTransactions.add(txn);
    }
}
