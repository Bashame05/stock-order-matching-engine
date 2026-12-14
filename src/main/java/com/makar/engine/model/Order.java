package com.makar.engine.model;

import com.makar.engine.enums.Side;

public class Order {
    private final long orderId;
    private final Side orderSide;
    private final long orderPrice;
    private final int originalQuantity;
    private int remainingQuantity;
    private final long arrivalSequenceNumber;

    public Order(long orderId, Side orderSide, long orderPrice, int originalQuantity, long arrivalSequenceNumber) {
        this.orderId = orderId;
        if (orderSide == null) {
            throw new NullPointerException("orderSide is null");
        }
        this.orderSide = orderSide;
        if(orderPrice <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero");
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
                ", orderSide=" + orderSide +
                ", orderPrice=" + orderPrice +
                ", originalQuantity=" + originalQuantity +
                ", remainingQuantity=" + remainingQuantity +
                ", arrivalSequenceNumber=" + arrivalSequenceNumber +
                '}';
    }
}
