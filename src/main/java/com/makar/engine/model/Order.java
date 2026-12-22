package com.makar.engine.model;

import com.makar.engine.enums.OrderType;
import com.makar.engine.enums.Side;

public class Order {
    private final long orderId;
    private final OrderType orderType;
    private final Side orderSide;
    private final long orderPrice;
    private final int originalQuantity;
    private int remainingQuantity;
    private final long arrivalSequenceNumber;

    public Order(long orderId,OrderType orderType, Side orderSide, long orderPrice, int originalQuantity, long arrivalSequenceNumber) {
        this.orderId = orderId;
        if(orderType == null){
            throw new NullPointerException("OrderType cannot be null");
        }
        this.orderType = orderType;
        if (orderSide == null) {
            throw new NullPointerException("orderSide is null");
        }
        this.orderSide = orderSide;
        if(orderType == OrderType.LIMIT) {
            if(orderPrice <= 0) {
                throw new IllegalArgumentException("Price for limit orders must be greater than zero");
            }
        }
        if(orderType == OrderType.MARKET) {
            if(orderPrice != 0){
                throw new IllegalArgumentException("Price for market orders must be zero");
            }
        }
        this.orderPrice = orderPrice;
        if(originalQuantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
        this.originalQuantity = originalQuantity;
        this.arrivalSequenceNumber = arrivalSequenceNumber;
        this.remainingQuantity = originalQuantity;
    }

    public long getOrderId() {
        return orderId;
    }

    public Side getOrderSide() {
        return orderSide;
    }

    public long getOrderPrice() {
        return orderPrice;
    }

    public int getOriginalQuantity() {
        return originalQuantity;
    }

    public int getRemainingQuantity() {
        return remainingQuantity;
    }

    public void fill(int quantity) {
        if (quantity <= 0 || quantity > remainingQuantity) {
            throw new IllegalArgumentException("Quantity must be greater than zero and less than original quantity");
        }
        this.remainingQuantity = remainingQuantity-quantity;
    }
    public boolean isFilled(){
        return remainingQuantity == 0;
    }

    public long getArrivalSequenceNumber() {
        return arrivalSequenceNumber;
    }

    @Override
    public String toString() {
        return "Order{" +
                "orderId=" + orderId +
                ", orderType=" + orderType +
                ", orderSide=" + orderSide +
                ", orderPrice=" + orderPrice +
                ", originalQuantity=" + originalQuantity +
                ", remainingQuantity=" + remainingQuantity +
                ", arrivalSequenceNumber=" + arrivalSequenceNumber +
                '}';
    }

    public OrderType getOrderType() {
        return orderType;
    }
}
