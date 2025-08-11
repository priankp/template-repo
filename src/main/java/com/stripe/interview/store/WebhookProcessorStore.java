package com.stripe.interview.store;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class WebhookProcessorStore {

    private final ObjectMapper objectMapper;
    private final ConcurrentHashMap<String, Long> processedIds;
    private final ScheduledExecutorService cleanupExecutor;

    public WebhookProcessorStore(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        processedIds = new ConcurrentHashMap<>();
        // Start background cleanup task
//        this.cleanupExecutor = Executors.newSingleThreadScheduledExecutor(r -> {
//            return new Thread(r, "webhook-cleanup-thread");
//            t.setDaemon(true);
//            return t;
//        });
//
//        this.cleanupExecutor.scheduleAtFixedRate(
//                this::evictOldEntries,
//                20, // initial delay
//                20, // repeat interval
//                TimeUnit.SECONDS
//        );


        this.cleanupExecutor = Executors.newSingleThreadScheduledExecutor(t -> {
            Thread thread = new Thread();
            thread.setDaemon(true);
            return thread;
        });
        cleanupExecutor.scheduleAtFixedRate(
                this::evictOldEntries,
                20,
                20,
                TimeUnit.SECONDS
        );
    }

    public boolean processWebhook(String rawBody, Long ttlSec) throws JsonProcessingException {
        Optional<String> optId = extractId(rawBody);
        if (optId.isEmpty()) {
            return false;
        }
        processedIds.put(optId.get(), Instant.now().toEpochMilli() + ttlSec*1000);
        return true;
    }

    public boolean isAlreadyProcessed(String rawBody) throws JsonProcessingException {
        Optional<String> optId = extractId(rawBody);
        if (optId.isEmpty()) {
            return true;
        }
        return processedIds.containsKey(optId.get());
    }

    private Optional<String> extractId(String rawBody) throws JsonProcessingException {
        JsonNode parentNode = objectMapper.readTree(rawBody);
        JsonNode idNode = parentNode.get("id");
        if (Objects.isNull(idNode) || !idNode.isTextual()) {
            return Optional.empty();
        } else {
            return Optional.of(idNode.asText());
        }

//
//        HashMap<String, Object> allObject = objectMapper.readValue(rawBody, new TypeReference<>(){});
//        Object optId = allObject.get("id");
//        if (Objects.isNull(optId) || !(optId instanceof String)) {
//            return Optional.empty();
//        } else {
//            return Optional.of((String) optId);
//        }
     }

    public void evictOldEntries() {
        long currentTimestamp = Instant.now().toEpochMilli();
        for(Map.Entry<String, Long> entry: processedIds.entrySet()) {
            if (entry.getValue() <= currentTimestamp) {
                processedIds.remove(entry.getKey());
            }
        }
    }
}
