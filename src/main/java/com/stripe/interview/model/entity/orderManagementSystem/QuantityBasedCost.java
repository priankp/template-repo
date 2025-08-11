package com.stripe.interview.model.entity.orderManagementSystem;


public class QuantityBasedCost {
    private int minQuantity;
    private int maxQuantity;
    private int cost;

    public QuantityBasedCost(int cost) {
        this.minQuantity = 0;
        this.maxQuantity = Integer.MAX_VALUE;
        this.cost = cost;
    }

    public QuantityBasedCost(int minQuantity, int maxQuantity, int cost) {
        this.minQuantity = minQuantity;
        this.maxQuantity = maxQuantity;
        this.cost = cost;
    }

    public QuantityBasedCost(int cost, int minQuantity) {
        this.minQuantity = minQuantity;
        this.maxQuantity = Integer.MAX_VALUE;
        this.cost = cost;
    }

    public void setMinQuantity(int minQuantity) {
        this.minQuantity = minQuantity;
    }

    public void setMaxQuantity(int maxQuantity) {
        this.maxQuantity = maxQuantity;
    }

    public void setCost(int cost) {
        this.cost = cost;
    }

    public int getMinQuantity() {
        return minQuantity;
    }

    public int getMaxQuantity() {
        return maxQuantity;
    }

    public int getCost() {
        return cost;
    }
}