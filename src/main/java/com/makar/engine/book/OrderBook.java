package com.makar.engine.book;

import com.makar.engine.enums.CancellationStatus;
import com.makar.engine.enums.OrderType;
import com.makar.engine.enums.Side;
import com.makar.engine.model.CancellationResult;
import com.makar.engine.model.Order;

import java.util.*;

class OrderBook {
    private final NavigableMap<Long, Deque<Order>> buyOrders;
    private final NavigableMap<Long, Deque<Order>> sellOrders;
    private final Map<Long, Order> orderLookup;

    OrderBook() {
        this.buyOrders = new TreeMap<>(Comparator.reverseOrder());
        this.sellOrders = new TreeMap<>();
        this.orderLookup = new HashMap<>();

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
        if(order.getOrderType() == OrderType.MARKET){
            throw new IllegalStateException("OrderType MARKET cannot be rested");
        }
        if (order.isFilled()) {
            throw new IllegalArgumentException("Order is already filled and cannot be added");
        }
        if(orderLookup.containsKey(order.getOrderId())) {
            throw new IllegalArgumentException("Order with this id already exists");
        }
        NavigableMap<Long, Deque<Order>> map = mapFor(order.getOrderSide());
        map.computeIfAbsent(order.getOrderPrice(), price -> new ArrayDeque<>()).add(order);
        orderLookup.put(order.getOrderId(), order);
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
        orderLookup.remove(orderId);
        return orderId;
    }
    CancellationResult cancelOrder(long orderId){
        if(orderId <= 0){
            throw new IllegalArgumentException("Order id must be greater than zero");
        }
        Order order = orderLookup.get(orderId);
        if(order == null){
            return new CancellationResult(
                    orderId,
                    CancellationStatus.NOT_FOUND,
                    0,
                    0
            );
        }
        NavigableMap<Long, Deque<Order>> map = mapFor(order.getOrderSide());
        Deque<Order> orders = map.get(order.getOrderPrice());
        if(orders == null){
            throw new IllegalStateException("The lookup has the order, but there's no queue at its price for the order with id " + orderId);
        }
        boolean confirmation = orders.remove(order);
        if(!confirmation){
            throw new IllegalStateException("Lookup and book are out of sync for the order id: " + orderId);
        }
        orderLookup.remove(orderId);
        if(orders.isEmpty()){
            map.remove(order.getOrderPrice());
        }
        return new CancellationResult(
                orderId,
                CancellationStatus.CANCELLED,
                order.getOriginalQuantity(),
                order.getRemainingQuantity()
        );
    }
}
