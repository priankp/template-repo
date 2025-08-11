package com.stripe.interview.model.entity.orderManagementSystem;

import java.util.List;

public class ItemCost {
    public void setProduct(String product) {
        this.product = product;
    }

    public void setCosts(List<QuantityBasedCost> costs) {
        this.costs = costs;
    }

    public String getProduct() {
        return product;
    }

    public List<QuantityBasedCost> getCosts() {
        return costs;
    }

    private String product;
    private List<QuantityBasedCost> costs;

    public ItemCost(String product, List<QuantityBasedCost> costs) {
        this.product = product;
        this.costs = costs;
    }

    public ItemCost(String product, int cost) {
        this.product = product;
        this.costs = List.of(new QuantityBasedCost(cost));
    }
}
