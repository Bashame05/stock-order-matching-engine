package com.makar.engine.book;

import com.makar.engine.enums.OrderStatus;
import com.makar.engine.enums.OrderType;
import com.makar.engine.enums.Side;
import com.makar.engine.model.CancellationResult;
import com.makar.engine.model.Order;
import com.makar.engine.model.OrderResult;
import com.makar.engine.model.Trade;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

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
    public OrderResult placeLimitOrder(Side side,
                                       long price,
                                       int quantity){
        Order order = new Order(
                nextOrderId, OrderType.LIMIT,
                side,
                price,
                quantity,
                nextArrivalNumber
        );
        List<Trade> trades = new ArrayList<>();
        while(order.getRemainingQuantity() > 0){
            Optional<Order> optionalOrder = orderBook.peekFirstOrderAtBestPrice(getOppositeSide(side));
            if(optionalOrder.isEmpty()){
                break;
            }
            Order restingOrder = optionalOrder.get();
            if(!pricesOverlap(order.getOrderSide(),order.getOrderPrice(),restingOrder.getOrderPrice())){
                break;
            }
            int tradeQuantity = Math.min(order.getRemainingQuantity(),restingOrder.getRemainingQuantity());
            long tradePrice = restingOrder.getOrderPrice();
            trades.add(new Trade(
                    order.getOrderSide() == Side.BUY ? order.getOrderId() : restingOrder.getOrderId(),
                    order.getOrderSide() == Side.SELL ? order.getOrderId() : restingOrder.getOrderId(),
                    tradePrice,
                    tradeQuantity
            ));
            order.fill(tradeQuantity);
            restingOrder.fill(tradeQuantity);
            if(restingOrder.isFilled()){
                long removedId = orderBook.removeFirstOrderAtBestPrice(restingOrder.getOrderSide());
                if(removedId != restingOrder.getOrderId()){
                    throw new IllegalStateException("Incorrect Order has been removed");
                }
            }
        }
        nextOrderId++;
        nextArrivalNumber++;
        OrderStatus orderStatus;
        if(!order.isFilled()){
            orderBook.restOrder(order);
            orderStatus = order.getOriginalQuantity()==order.getRemainingQuantity() ? OrderStatus.NEW : OrderStatus.PARTIALLY_FILLED;
        }else{
            orderStatus = OrderStatus.FILLED;
        }
        return new OrderResult(order.getOrderId(), Collections.unmodifiableList(trades),order.getRemainingQuantity(), orderStatus);
    }
    private boolean pricesOverlap(Side incomingOrderSide,long incomingPrice,long restingPrice){
        if(incomingOrderSide.equals(Side.BUY)){
            return incomingPrice >= restingPrice;
        }
        return incomingPrice <= restingPrice;
    }
    private Side getOppositeSide(Side side){
        if(side == Side.BUY){
            return Side.SELL;
        }
        return Side.BUY;
    }
    /*for the matching loop now
    first check the opposite side for best price
    if it overlaps a trade will happen
    so we compute the trade quantity ie the smaller quantity between the two
    then we record the trade with the resting order price,
    and then we call fill on those orders and if the resting order gets filled we remove it
    stop when the incoming order is either filled or no trade is possible
    only after the loop ends we finally rest the order if it still has quantity left
    and decide the final status */

    public CancellationResult cancelOrder(long orderId){
        return  orderBook.cancelOrder(orderId);
    }

    public OrderResult placeMarketOrder(Side side , int quantity){
        Order order = new Order(
                nextOrderId,
                OrderType.MARKET,
                side,
                0,
                quantity,
                nextArrivalNumber
        );
        List<Trade> trades = new ArrayList<>();
        while(order.getRemainingQuantity() > 0){
            Optional<Order> optionalOrder = orderBook.peekFirstOrderAtBestPrice(getOppositeSide(side));
            if(optionalOrder.isEmpty()){
                break;
            }
            Order restingOrder = optionalOrder.get();
            int tradeQuantity = Math.min(order.getRemainingQuantity(),restingOrder.getRemainingQuantity());
            long tradePrice = restingOrder.getOrderPrice();
            trades.add(new Trade(
                    order.getOrderSide() == Side.BUY ? order.getOrderId() : restingOrder.getOrderId(),
                    order.getOrderSide() == Side.SELL ? order.getOrderId() : restingOrder.getOrderId(),
                    tradePrice,
                    tradeQuantity
            ));
            order.fill(tradeQuantity);
            restingOrder.fill(tradeQuantity);
            if(restingOrder.isFilled()){
                long removedId = orderBook.removeFirstOrderAtBestPrice(restingOrder.getOrderSide());
                if(removedId != restingOrder.getOrderId()){
                    throw new IllegalStateException("Incorrect Order has been removed");
                }
            }
        }
        nextOrderId++;
        nextArrivalNumber++;
        OrderStatus orderStatus;
        if(order.isFilled()){
            orderStatus = OrderStatus.FILLED;
        }else{
            orderStatus = OrderStatus.DROPPED;
        }
        return new OrderResult(order.getOrderId(), Collections.unmodifiableList(trades),order.getRemainingQuantity(), orderStatus);
    }
}
