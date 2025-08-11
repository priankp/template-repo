package com.stripe.interview.model.entity.paymentprocessor;

public class TransactionResult {
    private boolean success;
    private String message;            // if failure, human-readable
    private Transaction transaction;   // same object on success

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Transaction getTransaction() {
        return transaction;
    }

    public void setTransaction(Transaction transaction) {
        this.transaction = transaction;
    }

    public TransactionResult(boolean success, String message, Transaction transaction) {
        this.success = success;
        this.message = message;
        this.transaction = transaction;
    }

    public TransactionResult(Transaction transaction) {
        this.success = true;
        this.message = "Transaction Created Successfully";
        this.transaction = transaction;
    }
}