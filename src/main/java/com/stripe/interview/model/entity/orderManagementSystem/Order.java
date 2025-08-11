package com.stripe.interview.model.entity.orderManagementSystem;

import com.stripe.interview.model.entity.orderManagementSystem.LineItem;

import java.util.List;


public class Order {
    private String country;
    private List<LineItem> items;

    public Order(String country, List<LineItem> items) {
        this.country = country;
        this.items = items;
    }

    public String getCountry() {
        return country;
    }

    public List<LineItem> getItems() {
        return items;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public void setItems(List<LineItem> items) {
        this.items = items;
    }
}