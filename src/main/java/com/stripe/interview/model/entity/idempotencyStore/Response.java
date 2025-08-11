package com.stripe.interview.model.entity.idempotencyStore;

public class Response {
    private int status;      // e.g., 200, 402, 409
    private String bodyJson; // raw JSON string (as sent to client)

    public Response(int status, String bodyJson) {
        this.status = status;
        this.bodyJson = bodyJson;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getBodyJson() {
        return bodyJson;
    }

    public void setBodyJson(String bodyJson) {
        this.bodyJson = bodyJson;
    }
}
