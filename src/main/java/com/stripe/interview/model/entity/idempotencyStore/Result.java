package com.stripe.interview.model.entity.idempotencyStore;

import com.stripe.interview.model.enums.ResultKind;

import java.util.Optional;

public class Result {
    private ResultKind kind;
    private Optional<Response> replayResponse;

    public Result(ResultKind kind, Optional<Response> replayResponse) {
        this.kind = kind;
        this.replayResponse = replayResponse;
    }

    public Result(ResultKind kind) {
        this.kind = kind;
        this.replayResponse = Optional.empty();
    }

    public ResultKind getKind() {
        return kind;
    }

    public void setKind(ResultKind kind) {
        this.kind = kind;
    }

    public Optional<Response> getReplayResponse() {
        return replayResponse;
    }

    public void setReplayResponse(Optional<Response> replayResponse) {
        this.replayResponse = replayResponse;
    }
}
