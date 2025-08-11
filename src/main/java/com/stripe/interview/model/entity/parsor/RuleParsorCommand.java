package com.stripe.interview.model.entity.parsor;

import java.util.List;

public class RuleParsorCommand extends ParsorCommand {
    private String id;
    private String sourceId;
    private String condition;
    private String actions;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSourceId() {
        return sourceId;
    }

    public void setSourceId(String sourceId) {
        this.sourceId = sourceId;
    }

    public String getCondition() {
        return condition;
    }

    public void setCondition(String condition) {
        this.condition = condition;
    }

    public String getActions() {
        return actions;
    }

    public void setActions(String actions) {
        this.actions = actions;
    }

    public RuleParsorCommand(String id, String sourceId, String condition, String actions) {
        this.id = id;
        this.sourceId = sourceId;
        this.condition = condition;
        this.actions = actions;
    }
}
