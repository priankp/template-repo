package com.stripe.interview.service;

import com.stripe.interview.model.entity.idempotencyStore.Response;
import com.stripe.interview.model.entity.idempotencyStore.Result;
import com.stripe.interview.store.IdempotencyStore;

import java.util.Optional;

public class IdempotencyService {

    private final IdempotencyStore idempotencyStore;

    public IdempotencyService(IdempotencyStore idempotencyStore) {
        this.idempotencyStore = idempotencyStore;
    }

    public Result record(String key, String requestHash, long ttlSeconds) {
        return idempotencyStore.record(key, requestHash, ttlSeconds);
    }

    public boolean submitResponse(String key, Response response) {
        return idempotencyStore.submitResponse(key, response);
    }

    public Optional<Response> fetchResponse(String key) {
        return idempotencyStore.fetchResponse(key);
    }

    public void evictResponse() {
        idempotencyStore.evictResponse();
    }
}
