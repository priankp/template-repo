package com.stripe.interview;

import com.stripe.interview.service.WebhookVerifierService;
import org.junit.Test;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.time.Instant;
import java.util.Base64;
import java.util.List;

import static org.junit.Assert.*;

public class WebhookVerifierServiceTest {

    @Test
    public void testExpiredWebhook() throws Exception {
        WebhookVerifierService webhookVerifierService = new WebhookVerifierService();

        assertFalse(
            webhookVerifierService.verifyWebhook(
                    "{\"id\":\"evt_123\",\"type\":\"payment.succeeded\"}",
                    "t=1733515200,v1=213213214124213asdcqwee,v0=deadbeef",
                    List.of("whsec_live_ABC", "PPdasda"),
                    3000,
                    3000
        ));
    }

    @Test
    public void testWithWrongFormatTimestampWebhook() throws Exception {
        WebhookVerifierService webhookVerifierService = new WebhookVerifierService();

        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                webhookVerifierService.verifyWebhook(
                        "{\"id\":\"evt_123\",\"type\":\"payment.succeeded\"}",
                        "t=hedasa,v1=213213214124213asdcqwee,v0=deadbeef",
                        List.of("whsec_live_ABC", "PPdasda"),
                        3000,
                        3000
                ));
        assertEquals(exception.getMessage(), "Timestamp is not integer");
    }

    @Test
    public void testWithNoTimestampWebhook() throws Exception {
        WebhookVerifierService webhookVerifierService = new WebhookVerifierService();

        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                webhookVerifierService.verifyWebhook(
                        "{\"id\":\"evt_123\",\"type\":\"payment.succeeded\"}",
                        "v1=213213214124213asdcqwee, v1=213213214124213asdcqwewqe, v1=213213214124213asdcqwedsdde,v0=deadbeef",
                        List.of("whsec_live_ABC", "PPdasda"),
                        3000,
                        3000
                ));
        assertEquals(exception.getMessage(), "No timestamp exists");
    }

    @Test
    public void testWithActualEvent() throws Exception {
        WebhookVerifierService webhookVerifierService = new WebhookVerifierService();
        long currentTimestamp = Instant.now().toEpochMilli();
        assertTrue(
                webhookVerifierService.verifyWebhook(
                        "{\"id\":\"evt_123\",\"type\":\"payment.succeeded\"}",
                        "t=" + currentTimestamp +",v1=213213214124213asdcqwee,v0=deadbeef,v1="+computeHash("whsec_live_ABC",currentTimestamp + "."+ "{\"id\":\"evt_123\",\"type\":\"payment.succeeded\"}"),
                        List.of("whsec_live_ABC", "PPdasda"),
                        3000,
                        3000
                ));
    }

    @Test
    public void testWithActualEventWithDuplicateEntry() throws Exception {
        WebhookVerifierService webhookVerifierService = new WebhookVerifierService();
        long currentTimestamp = Instant.now().toEpochMilli();
        assertTrue(
                webhookVerifierService.verifyWebhook(
                        "{\"id\":\"evt_123\",\"type\":\"payment.succeeded\"}",
                        "t=" + currentTimestamp +",v1=213213214124213asdcqwee,v0=deadbeef,v1="+computeHash("whsec_live_ABC",currentTimestamp + "."+ "{\"id\":\"evt_123\",\"type\":\"payment.succeeded\"}"),
                        List.of("whsec_live_ABC", "PPdasda"),
                        3000,
                        3000
                ));

        assertFalse(
                webhookVerifierService.verifyWebhook(
                        "{\"id\":\"evt_123\",\"type\":\"payment.succeeded\"}",
                        "t=" + currentTimestamp +",v1=213213214124213asdcqwee,v0=deadbeef,v1="+computeHash("whsec_live_ABC",currentTimestamp + "."+ "{\"id\":\"evt_123\",\"type\":\"payment.succeeded\"}"),
                        List.of("whsec_live_ABC", "PPdasda"),
                        3000,
                        3000
                ));
    }

    public static String computeHash(String key, String data) throws Exception {
        Mac sha256_HMAC = Mac.getInstance("HmacSHA256");
        SecretKeySpec secret_key = new SecretKeySpec(key.getBytes("UTF-8"), "HmacSHA256");
        sha256_HMAC.init(secret_key);
        return Base64.getEncoder().encodeToString(sha256_HMAC.doFinal(data.getBytes("UTF-8")));
    }
}
