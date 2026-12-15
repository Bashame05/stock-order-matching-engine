package com.makar.engine.book;

import com.makar.engine.enums.Side;
import com.makar.engine.model.Order;

import java.util.*;

class OrderBook {
    private final NavigableMap<Long, Deque<Order>> buyOrders;
    private final NavigableMap<Long, Deque<Order>> sellOrders;

    OrderBook() {
        this.buyOrders = new TreeMap<>(Comparator.reverseOrder());
        this.sellOrders = new TreeMap<>();

    }
    private NavigableMap<Long, Deque<Order>> mapFor(Side side) {
        if (side == null) {
            throw new NullPointerException("Side cannot be null");
        }
        NavigableMap<Long, Deque<Order>> map;
        if (side == Side.BUY) {
            map = buyOrders;
        }else{
            map = sellOrders;
        }
        return map;
    }
    void restOrder(Order order) {
        if (order == null) {
            throw new NullPointerException("Order cannot be null");
        }
        if (order.isFilled()) {
            throw new IllegalArgumentException("Order is already filled and cannot be added");
        }
        NavigableMap<Long, Deque<Order>> map = mapFor(order.getOrderSide());
        map.computeIfAbsent(order.getOrderPrice(), price -> new ArrayDeque<>()).add(order);
    }

    Optional<Long> bestBuyPrice() {
        if (buyOrders.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(buyOrders.firstKey());
    }

    Optional<Long> bestSellPrice() {
        if (sellOrders.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(sellOrders.firstKey());
    }

    List<Order> ordersAtAPrice(long price, Side side) {
        if (price <= 0) {
            throw new IllegalArgumentException("Input a valid price");
        }
        if (side == null) {
            throw new NullPointerException("Side cannot be null");
        }
        NavigableMap<Long, Deque<Order>> map = mapFor(side);
        Deque<Order> orders = map.get(price);
        if (orders == null) {
            return List.of();
        }
        return orders.stream().toList();
    }

    Optional<Order> peekFirstOrderAtBestPrice(Side side) {
        NavigableMap<Long, Deque<Order>> map = mapFor(side);
        if (map.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(map.firstEntry().getValue().getFirst());
    }
    long removeFirstOrderAtBestPrice(Side side){
        NavigableMap<Long, Deque<Order>> map = mapFor(side);
        if (map.isEmpty()) {
            throw new IllegalStateException("Nothing to remove");
        }
        Map.Entry<Long, Deque<Order>> entry = map.firstEntry();
        Deque<Order> orders = entry.getValue();
        long orderId = orders.removeFirst().getOrderId();
        if(orders.isEmpty()){
            map.remove(entry.getKey());
        }
        return orderId;
    }

}
