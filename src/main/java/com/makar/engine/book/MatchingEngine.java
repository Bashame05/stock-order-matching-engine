package com.makar.engine.book;

import com.makar.engine.enums.OrderStatus;
import com.makar.engine.enums.Side;
import com.makar.engine.model.Order;
import com.makar.engine.model.OrderResult;

import java.util.List;

public class MatchingEngine {
    private final OrderBook orderBook;
    private long nextArrivalNumber;
    private long nextOrderId;
    public MatchingEngine(){
        this.orderBook = new OrderBook();
        this.nextArrivalNumber = 1;
        this.nextOrderId = 1;
    }
    OrderBook getOrderBook() {
        return orderBook;
    }
    public OrderResult placeOrder(Side side,
                                  long price,
                                  int quantity){
        Order order = new Order(
                nextOrderId,
                side,
                price,
                quantity,
                nextArrivalNumber
        );
        nextOrderId++;
        nextArrivalNumber++;
        orderBook.restOrder(order);
        return new OrderResult(order.getOrderId(),List.of(),order.getRemainingQuantity(), OrderStatus.NEW);
    }
}
