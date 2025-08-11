package com.stripe.interview.model.entity.parsor;

import java.util.List;

public class QueryParsorCommand extends ParsorCommand {
    private String id;
    private String ruleId;
    private List<String> select;
    private String orderBy;
    private boolean asc;
    private int limit;


    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getRuleId() {
        return ruleId;
    }

    public void setRuleId(String ruleId) {
        this.ruleId = ruleId;
    }

    public List<String> getSelect() {
        return select;
    }

    public void setSelect(List<String> select) {
        this.select = select;
    }

    public String getOrderBy() {
        return orderBy;
    }

    public void setOrderBy(String orderBy) {
        this.orderBy = orderBy;
    }

    public boolean isAsc() {
        return asc;
    }

    public void setAsc(boolean asc) {
        this.asc = asc;
    }

    public int getLimit() {
        return limit;
    }

    public void setLimit(int limit) {
        this.limit = limit;
    }

    public QueryParsorCommand(String id, String ruleId, List<String> select, String orderBy, boolean asc, int limit) {
        this.id = id;
        this.ruleId = ruleId;
        this.select = select;
        this.orderBy = orderBy;
        this.asc = asc;
        this.limit = limit;
    }
}
