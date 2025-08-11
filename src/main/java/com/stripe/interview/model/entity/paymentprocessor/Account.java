package com.stripe.interview.model.entity.paymentprocessor;

import com.stripe.interview.model.enums.AccountType;

import java.math.BigDecimal;

public class Account {
    private String accountId;          // unique, non-null
    private AccountType type;
    private BigDecimal balance;              // mutable, starts at ZERO
    private String currency;           // ISO 4217 code, e.g. "USD"

    public Account(String accountId, AccountType type, BigDecimal balance, String currency) {
        this.accountId = accountId;
        this.type = type;
        this.balance = balance;
        this.currency = currency;
    }

    public String getAccountId() {
        return accountId;
    }

    public void setAccountId(String accountId) {
        this.accountId = accountId;
    }

    public AccountType getType() {
        return type;
    }

    public void setType(AccountType type) {
        this.type = type;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }
}