package com.stripe.interview;


import com.stripe.interview.model.entity.orderManagementSystem.ItemCost;
import com.stripe.interview.model.entity.orderManagementSystem.LineItem;
import com.stripe.interview.model.entity.orderManagementSystem.Order;
import com.stripe.interview.model.entity.orderManagementSystem.QuantityBasedCost;
import com.stripe.interview.service.OrderTrackingService;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

public class OrderTrackingServiceTest {

    OrderTrackingService orderTrackingService = new OrderTrackingService();


    @Test
    public void testQuantityForUsOrder_happyCase() {
        Order order = buildBaseOrderRequest("US");
        List<ItemCost> inventory = buildBaseInventoryCost("US");

        int shippingCost = orderTrackingService.calculateShippingCost(order, inventory);
        assertEquals(shippingCost, 16000);
    }

    @Test
    public void testQuantityForCAOrder_happyCase() {
        Order order = buildBaseOrderRequest("CA");
        List<ItemCost> inventory = buildBaseInventoryCost("CA");

        int shippingCost = orderTrackingService.calculateShippingCost(order, inventory);
        assertEquals(shippingCost, 20500);
    }

    @Test
    public void testQuantityForCAOrderWhenItemNotInInventory() {
        Order order = buildBaseOrderRequest("CA");
        List<ItemCost> inventory = buildBaseInventoryCost("CA");
        List<LineItem> currentOrder = new ArrayList<>(order.getItems());
        currentOrder.add(new LineItem("DUMMY", 5));
        order.setItems(currentOrder);
        RuntimeException exception = assertThrows(RuntimeException.class, () -> orderTrackingService.calculateShippingCost(order, inventory));
        assertEquals(exception.getMessage(), "Given order is not present in our catalogue");
    }

    @Test
    public void testUsOrderWithQuantityBasedCost() {
        Order order = buildBaseOrderRequest("US");
        List<ItemCost> inventory = buildBaseInventoryCostWithQuantityBasedCost("US");

        int shippingCost = orderTrackingService.calculateShippingCost(order, inventory);
        assertEquals(shippingCost, 15800);
    }


    @Test
    public void testCAOrderWithQuantityBasedCost() {
        Order order = buildBaseOrderRequest("CA");
        List<ItemCost> inventory = buildBaseInventoryCostWithQuantityBasedCost("CA");

        int shippingCost = orderTrackingService.calculateShippingCost(order, inventory);
        assertEquals(shippingCost, 20200);
    }

    private Order buildBaseOrderRequest(String countryCode) {
        Order usOrder = new Order("US", List.of(new LineItem("mouse", 20), new LineItem("laptop", 5)));
        Order caOrder = new Order("CA", List.of(new LineItem("mouse", 20), new LineItem("laptop", 5)));
        if (countryCode.equals("US")) return usOrder;
        return caOrder;
    }

    private List<ItemCost> buildBaseInventoryCost(String countryCode) {
        var shippingCosts = new HashMap<String, List<ItemCost>>();
        shippingCosts.put("US", List.of(new ItemCost("mouse", 550), new ItemCost("laptop", 1000)));
        shippingCosts.put("CA", List.of(new ItemCost("mouse", 750), new ItemCost("laptop", 1100)));
        return shippingCosts.get(countryCode);
    }

    private List<ItemCost> buildBaseInventoryCostWithQuantityBasedCost(String countryCode) {
        var shippingCosts = new HashMap<String, List<ItemCost>>();
        shippingCosts.put("US", List.of(
                        new ItemCost(
                                "mouse",
                                List.of(
                                        new QuantityBasedCost(550, 0))
                        ),
                        new ItemCost(
                                "laptop",
                                List.of(
                                        new QuantityBasedCost(0, 2, 1000),
                                        new QuantityBasedCost(3, 4, 950),
                                        new QuantityBasedCost(900, 5)
                                )
                        )
                )
        );
        shippingCosts.put("CA",
                List.of(
                        new ItemCost(
                                "mouse",
                                List.of(new QuantityBasedCost(750, 0))
                        ),
                        new ItemCost(
                                "laptop",
                                List.of(
                                        new QuantityBasedCost(0, 2, 1100),
                                        new QuantityBasedCost(1000, 3)
                                )
                        )
                )
        );
        return shippingCosts.get(countryCode);
    }
}


/*
     "CA": [
         {
             "product": "mouse",
             "costs": [
                 {
                     "minQuantity": 0,
                     "maxQuantity": null,
                     "cost": 750
                 }
             ]
         },
         {
             "product": "laptop",
             "costs": [
                 {
                     "minQuantity": 0,
                     "maxQuantity": 2,
                     "cost": 1100
                 },
                 {
                     "minQuantity": 3,
                     "maxQuantity": null,
                     "cost": 1000
                 }
             ]
         }
     ]
 }

*/