package com.stripe.interview.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.stripe.interview.store.WebhookProcessorStore;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.time.Instant;
import java.util.*;

public class WebhookVerifierService {

    private final WebhookProcessorStore webhookProcessorStore;

    private static final String TIMESTAMP_HEADER_SIGNATURE = "TIMESTAMP";
    private static final String SECRET_HEADER_SIGNATURE = "V1";

    public WebhookVerifierService() {
        this.webhookProcessorStore = new WebhookProcessorStore(new ObjectMapper());
    }

    /**
     * Verifies a Stripe-like webhook signature header against one or more secrets.
     *
     * Rules:
     *  - Parse Stripe-Signature header of the form: "t=1702339200,v1=<hex>,v1=<hex>,v0=<ignored>,foo=bar"
     *  - Extract the most recent numeric t, and all v1 values (ignore others, order can vary).
     *  - Compute expected sig for each provided secret: hex(HMAC_SHA256(secret, t + "." + rawBody))
     *  - If any expected sig equals any provided v1 (constant-time compare), signatures are OK.
     *  - Also enforce time tolerance: |t - now(UTC)| <= toleranceSeconds.
     *
     * @param rawBody           the exact request body bytes as a String (UTF-8)
     * @param stripeSignature   the exact Stripe-Signature header value
     * @param endpointSecrets   one or more secrets (first is current, others are previous/next)
     * @param toleranceSeconds  freshness window in seconds (e.g., 300)
     * @return                  true if signature valid AND timestamp is within tolerance; false otherwise
     */
    public boolean verifyWebhook(String rawBody,
                          String stripeSignature,
                          List<String> endpointSecrets,
                          long toleranceSeconds,
                          long ttlSec) throws Exception {

        if (webhookProcessorStore.isAlreadyProcessed(rawBody)) {
            return false;
        }
        HashMap<String, List<String>> headers = extractRequiredHeaders(stripeSignature);
        if (!verifyFreshness(headers, toleranceSeconds)) {
            return false;
        }
        if (!validateSignatures(headers, rawBody, endpointSecrets)) {
            return false;
        }
        webhookProcessorStore.processWebhook(rawBody, ttlSec);
        webhookProcessorStore.evictOldEntries();
        return true;
    }

    private boolean validateSignatures(HashMap<String, List<String>> headers, String rawBody, List<String> endpointSecrets) throws Exception {
        List<String> allTimestamp = headers.getOrDefault(TIMESTAMP_HEADER_SIGNATURE, new ArrayList<>());
        if (allTimestamp.isEmpty()) {
            throw new RuntimeException("No timestamp exists");
        }
        String latestTimestamp = allTimestamp.get(0);
        HashSet<String> allPossibleSecrets = new HashSet<>();
        for (String secrets: endpointSecrets) {
            allPossibleSecrets.add(computeSHA256Hash(rawBody, latestTimestamp, secrets));
        }
        Set<String> allSecretFromHeader = new HashSet<>(headers.getOrDefault(SECRET_HEADER_SIGNATURE, new ArrayList<>()));
        allSecretFromHeader.retainAll(allPossibleSecrets);
        return !allSecretFromHeader.isEmpty();
    }

    private String computeSHA256Hash(String rawBody, String latestTimestamp, String secret) throws Exception {
        return encode(secret, latestTimestamp + "." + rawBody);
    }

    public static String encode(String key, String data) throws Exception {
        Mac sha256_HMAC = Mac.getInstance("HmacSHA256");
        SecretKeySpec secret_key = new SecretKeySpec(key.getBytes("UTF-8"), "HmacSHA256");
        sha256_HMAC.init(secret_key);
        return Base64.getEncoder().encodeToString(sha256_HMAC.doFinal(data.getBytes("UTF-8")));
    }

    private HashMap<String, List<String>> extractRequiredHeaders(String stripeSignature) {
        HashMap<String, List<String>> headers = new HashMap<>();
        List<String> allHeaders = List.of(stripeSignature.split(","));

        for (String header: allHeaders) {
            if (header.startsWith("t=")) {
                if (!header.substring(2).matches("^\\d+$")) {
                    throw new RuntimeException("Timestamp is not integer");
                }

                List<String> currentTimestamps = headers.getOrDefault(TIMESTAMP_HEADER_SIGNATURE, new ArrayList<>());
                if (currentTimestamps.isEmpty()) {
                    currentTimestamps.add(header.substring(2));
                } else {
                    currentTimestamps.set(0, String.valueOf(Math.max(Integer.parseInt(currentTimestamps.get(0)), Integer.parseInt(header.substring(2)))));
                }
                headers.put(TIMESTAMP_HEADER_SIGNATURE, currentTimestamps);
            }

            if (header.startsWith("v1=")) {
                List<String> currentSecrets = headers.getOrDefault(SECRET_HEADER_SIGNATURE, new ArrayList<>());
                currentSecrets.add(header.substring(3));
                headers.put(SECRET_HEADER_SIGNATURE, currentSecrets);
            }
        }

        return headers;
    }

    private boolean verifyFreshness(HashMap<String, List<String>> headers, long toleranceSeconds) {
        List<String> allTimestamp = headers.getOrDefault(TIMESTAMP_HEADER_SIGNATURE, new ArrayList<>());
        if (allTimestamp.isEmpty()) {
            throw new RuntimeException("No timestamp exists");
        }
        String latestTimestamp = allTimestamp.get(0);
        long currentTimestamp = Instant.now().toEpochMilli();
        return currentTimestamp - Long.parseLong(latestTimestamp) < 1000*toleranceSeconds;
    }
}
