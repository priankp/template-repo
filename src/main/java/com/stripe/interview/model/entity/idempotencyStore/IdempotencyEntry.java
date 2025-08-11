package com.stripe.interview.model.entity.idempotencyStore;

import java.util.Optional;
import java.util.concurrent.locks.ReentrantLock;

public class IdempotencyEntry {
    private Long expireBy;
    private String hash;
    private Optional<Response> optResponse;
    private ReentrantLock reentrantLock;

    public IdempotencyEntry(Long expireBy, String hash) {
        this.expireBy = expireBy;
        this.hash = hash;
        this.optResponse = Optional.empty();
        this.reentrantLock = new ReentrantLock();
    }

    public String getHash() {
        return hash;
    }

    public void setHash(String hash) {
        this.hash = hash;
    }

    public Optional<Response> getOptResponse() {
        return optResponse;
    }

    public void setOptResponse(Optional<Response> optResponse) {
        this.optResponse = optResponse;
    }

    public Long getExpireBy() {
        return expireBy;
    }

    public void setExpireBy(Long expireBy) {
        this.expireBy = expireBy;
    }

    public ReentrantLock getReentrantLock() {
        return reentrantLock;
    }

    public void setReentrantLock(ReentrantLock reentrantLock) {
        this.reentrantLock = reentrantLock;
    }
}
