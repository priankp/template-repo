package com.stripe.interview.store;

import com.stripe.interview.model.entity.idempotencyStore.IdempotencyEntry;
import com.stripe.interview.model.entity.idempotencyStore.Response;
import com.stripe.interview.model.entity.idempotencyStore.Result;
import com.stripe.interview.model.enums.ResultKind;

import java.time.Instant;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

public class IdempotencyStore {

    private final ConcurrentHashMap<String, IdempotencyEntry> responseMapping; // <key, hash, response>
    private static final int LOCK_TIMEOUT_MILLI_SEC  = 100;

    public IdempotencyStore() {
        this.responseMapping = new ConcurrentHashMap<>();
    }

    public Result record(String key, String requestHash, long ttlSeconds) {
        IdempotencyEntry optExistingIdempotencyKey = responseMapping.get(key);
        long currentTimestamp = Instant.now().toEpochMilli();
        long expiryBy = currentTimestamp + ttlSeconds * 1000;
        if (optExistingIdempotencyKey == null || optExistingIdempotencyKey.getExpireBy() < currentTimestamp) {
            responseMapping.put(key, new IdempotencyEntry(expiryBy, requestHash));
            return new Result(ResultKind.FIRST_SEEN);
        }
        try {
            ReentrantLock lock = optExistingIdempotencyKey.getReentrantLock();
            if (lock.tryLock(LOCK_TIMEOUT_MILLI_SEC, TimeUnit.MILLISECONDS)) {
                try {
                    if (!optExistingIdempotencyKey.getHash().equals(requestHash)) {
                        return new Result(ResultKind.CONFLICT);
                    }
                    return new Result(ResultKind.REPLAY, optExistingIdempotencyKey.getOptResponse());
                } finally {
                    lock.unlock();
                }
            } else {
                return new Result(ResultKind.LOCK_NOT_ACQUIRED);
            }
        } catch (InterruptedException ex){
            return new Result(ResultKind.LOCK_NOT_ACQUIRED);
        } catch (Exception ex) {
            System.out.print("Caught Unknown exception" + ex.getMessage());
            throw ex;
        }
    }

    public boolean submitResponse(String key, Response response) {
        IdempotencyEntry optExistingIdempotencyKey = responseMapping.get(key);
        if (optExistingIdempotencyKey == null) {
            return false;
        }
        try {
            ReentrantLock lock = optExistingIdempotencyKey.getReentrantLock();
            if (lock.tryLock(LOCK_TIMEOUT_MILLI_SEC, TimeUnit.MILLISECONDS)) {
                try {
                    optExistingIdempotencyKey.setOptResponse(Optional.of(response));
                    responseMapping.put(key, optExistingIdempotencyKey);
                    return true;
                } finally {
                    lock.unlock();
                }
            } else {
                return false;
            }
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<Response> fetchResponse(String key) {
        IdempotencyEntry optExistingIdempotencyKey = responseMapping.get(key);
        if (optExistingIdempotencyKey == null) {
            return Optional.empty();
        }
        ReentrantLock lock = optExistingIdempotencyKey.getReentrantLock();
        if (lock.isLocked()) {
            throw new RuntimeException("Updation is in process");
        }
        return optExistingIdempotencyKey.getOptResponse();
    }

    public void evictResponse() {
        long currentTime = Instant.now().toEpochMilli();
        responseMapping.entrySet().removeIf(entry -> {
            ReentrantLock lock = entry.getValue().getReentrantLock();
            return (!lock.isLocked() || !lock.hasQueuedThreads()) && entry.getValue().getExpireBy() < currentTime;
        });
    }
}
