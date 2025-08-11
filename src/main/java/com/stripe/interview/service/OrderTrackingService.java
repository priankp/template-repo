package com.stripe.interview.service;


import com.stripe.interview.model.entity.orderManagementSystem.ItemCost;
import com.stripe.interview.model.entity.orderManagementSystem.LineItem;
import com.stripe.interview.model.entity.orderManagementSystem.Order;
import com.stripe.interview.model.entity.orderManagementSystem.QuantityBasedCost;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

//@Service
//@RequiredArgsConstructor
public class OrderTrackingService {

    public int calculateShippingCost(Order order, List<ItemCost> allItemCost) {
        List<LineItem> orderItems = order.getItems();
        int totalCost = 0;
        for (LineItem item: orderItems) {
            Optional<ItemCost> currentProduct = allItemCost.stream().filter(it -> it.getProduct().equals(item.getProduct())).findFirst();
            if (currentProduct.isEmpty()) {
                throw new RuntimeException("Given order is not present in our catalogue"); // can send a custom exception as well
            }
            totalCost+=calculateItemCost(currentProduct.get(), item);
        }
        return totalCost;
    }

    private int calculateItemCost(ItemCost itemCost, LineItem item) {
        List<QuantityBasedCost> quantityBasedCost = new ArrayList<>(itemCost.getCosts());
        quantityBasedCost.sort((a, b) -> Integer.compare(a.getMinQuantity(), b.getMinQuantity()));
        int totalCost = 0;
        for(QuantityBasedCost inventoryCost : quantityBasedCost) {
            if (item.getQuantity() < inventoryCost.getMaxQuantity()) {
                if (inventoryCost.getMinQuantity() == 0) {
                    totalCost+=((item.getQuantity()-inventoryCost.getMinQuantity())*inventoryCost.getCost());
                } else {
                    totalCost+=((1+item.getQuantity()-inventoryCost.getMinQuantity())*inventoryCost.getCost());
                }
                return totalCost;
            } else {
                if (inventoryCost.getMinQuantity() == 0) {
                    totalCost+=((inventoryCost.getMaxQuantity()-inventoryCost.getMinQuantity())*inventoryCost.getCost());
                } else {
                    totalCost+=((1+inventoryCost.getMaxQuantity()-inventoryCost.getMinQuantity())*inventoryCost.getCost());
                }
            }
        }
        throw new RuntimeException("Cost not provided for the given quantity");
    }
}

/*

Order:
Country,
items: <productCode, quantity>

Shipping cost:
 - public String product;
 - public int cost;

OTS:
- calculateCost (shippingCost, order)

0-10 -> 50
10-20 -> 100
...
15 -> 50*10 + 5*100

 {
     "US": [
         {
             "product": "mouse",
             "costs": [
                 {
                     "minQuantity": 0,
                     "maxQuantity": null,
                     "cost": 550
                 }
             ]
         },
         {
             "product": "laptop",
             "costs": [
                 {
                     "minQuantity": 0,
                     "maxQuantity": 2,
                     "cost": 1000
                 },
                 {
                     "minQuantity": 3,
                     "maxQuantity": 4,
                     "cost": 950
                 },
                 {
                     "minQuantity": 5,
                     "maxQuantity": null,
                     "cost": 900
                 }
             ]
         }
     ],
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
