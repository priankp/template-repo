package com.stripe.interview.model.entity.orderManagementSystem;

public class LineItem {
    private String product;
    private int quantity;

    public LineItem(String product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public void setProduct(String product) {
        this.product = product;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }
}



