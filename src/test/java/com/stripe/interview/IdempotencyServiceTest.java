package com.stripe.interview;

import com.stripe.interview.model.entity.idempotencyStore.Response;
import com.stripe.interview.model.entity.idempotencyStore.Result;
import com.stripe.interview.model.enums.ResultKind;
import com.stripe.interview.service.IdempotencyService;
import com.stripe.interview.store.IdempotencyStore;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class IdempotencyServiceTest {

    @Test
    public void testHappyCase_recordAndFetch() {
        IdempotencyService idempotencyService = new IdempotencyService(new IdempotencyStore());
        String key = "id";
        String hash = "firstHash";

        Result recordResponse = idempotencyService.record(key, hash, 100);
        Optional<Response> fetchResponse = idempotencyService.fetchResponse(key);
        assertEquals(recordResponse.getKind().name(), ResultKind.FIRST_SEEN.name());
        assertTrue(recordResponse.getReplayResponse().isEmpty());
        assertTrue(fetchResponse.isEmpty());
    }

    @Test
    public void recordAndFetchWithDifferentHash() {
        IdempotencyService idempotencyService = new IdempotencyService(new IdempotencyStore());
        String key = "id";
        String hash = "firstHash";
        String secondHash = "secondHash";

        Result recordResponse = idempotencyService.record(key, hash, 100);
        Result recordResponsePart2 = idempotencyService.record(key, secondHash, 100);
        Optional<Response> fetchResponse = idempotencyService.fetchResponse(key);
        assertEquals(recordResponse.getKind().name(), ResultKind.FIRST_SEEN.name());
        assertTrue(recordResponse.getReplayResponse().isEmpty());
        assertEquals(recordResponsePart2.getKind().name(), ResultKind.CONFLICT.name());
        assertTrue(recordResponse.getReplayResponse().isEmpty());
        assertTrue(fetchResponse.isEmpty());
    }

    @Test
    public void recordAndFetchWithDuplicateHash_replay() {
        IdempotencyService idempotencyService = new IdempotencyService(new IdempotencyStore());
        String key = "id";
        String hash = "firstHash";

        Result recordResponse = idempotencyService.record(key, hash, 100);
        Result recordResponsePart2 = idempotencyService.record(key, hash, 100);
        Optional<Response> fetchResponse = idempotencyService.fetchResponse(key);
        assertEquals(recordResponse.getKind().name(), ResultKind.FIRST_SEEN.name());
        assertTrue(recordResponse.getReplayResponse().isEmpty());
        assertEquals(recordResponsePart2.getKind().name(), ResultKind.REPLAY.name());
        assertTrue(recordResponse.getReplayResponse().isEmpty());
        assertTrue(fetchResponse.isEmpty());
    }

    @Test
    public void recordAndFetchWithDuplicateHash_replayAndSubmitResponse() {
        IdempotencyService idempotencyService = new IdempotencyService(new IdempotencyStore());
        String key = "id";
        String hash = "firstHash";
        Response response = new Response(200, "bodyJson");

        Result recordResponse = idempotencyService.record(key, hash, 100);
        boolean submitResponseActionResponse = idempotencyService.submitResponse(key, response);
        Result recordResponsePart2 = idempotencyService.record(key, hash, 100);
        Optional<Response> fetchResponse = idempotencyService.fetchResponse(key);

        assertEquals(recordResponse.getKind().name(), ResultKind.FIRST_SEEN.name());
        assertTrue(recordResponse.getReplayResponse().isEmpty());

        assertEquals(recordResponsePart2.getKind().name(), ResultKind.REPLAY.name());
        assertTrue(recordResponsePart2.getReplayResponse().isPresent());
        assertEquals(recordResponsePart2.getReplayResponse().get().getStatus(), 200);
        assertEquals(recordResponsePart2.getReplayResponse().get().getBodyJson(), "bodyJson");

        assertTrue(fetchResponse.isPresent());
        assertEquals(fetchResponse.get().getStatus(), 200);
        assertEquals(fetchResponse.get().getBodyJson(), "bodyJson");

        assertTrue(submitResponseActionResponse);
    }

}
