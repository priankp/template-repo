package com.stripe.interview.model.entity.parsor;

import java.util.List;

public class SourceParsorCommand extends ParsorCommand {
    private String id;
    private String type;
    private List<String> fields;
    private String where;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public List<String> getFields() {
        return fields;
    }

    public void setFields(List<String> fields) {
        this.fields = fields;
    }

    public String getWhere() {
        return where;
    }

    public void setWhere(String where) {
        this.where = where;
    }

    public SourceParsorCommand(String id, String type, List<String> fields, String where) {
        this.id = id;
        this.type = type;
        this.fields = fields;
        this.where = where;
    }
}
