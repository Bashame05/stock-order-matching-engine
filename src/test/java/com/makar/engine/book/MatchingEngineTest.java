package com.makar.engine.book;

import com.makar.engine.enums.OrderStatus;
import com.makar.engine.enums.Side;
import com.makar.engine.model.Order;
import com.makar.engine.model.OrderResult;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class MatchingEngineTest {
    @Test
    public void buyOrderOnEmptyBookRestsAndReturnsNew(){
        MatchingEngine engine = new MatchingEngine();
        OrderResult result = engine.placeLimitOrder(Side.BUY,190,10);
        assertEquals(1,result.orderId());
        assertEquals(List.of(),result.tradeList());
        assertEquals(10,result.remainingQuantity());
        assertEquals(OrderStatus.NEW,result.orderStatus());

        OrderBook book = engine.getOrderBook();
        List<Order>  orderList = book.ordersAtAPrice(190,Side.BUY);
        assertEquals(1,orderList.size());
        assertEquals(1,orderList.getFirst().getOrderId());
        assertEquals(10,orderList.getFirst().getRemainingQuantity());
        assertTrue(book.ordersAtAPrice(190,Side.SELL).isEmpty());
    }
    @Test
    public void sellOrderOnEmptyBookRestsAndReturnsNew(){
        MatchingEngine engine = new MatchingEngine();
        OrderResult result = engine.placeLimitOrder(Side.SELL,190,10);
        assertEquals(1,result.orderId());
        assertEquals(List.of(),result.tradeList());
        assertEquals(10,result.remainingQuantity());
        assertEquals(OrderStatus.NEW,result.orderStatus());

        OrderBook book = engine.getOrderBook();
        List<Order>  orderList = book.ordersAtAPrice(190,Side.SELL);
        assertEquals(1,orderList.size());
        assertEquals(1,orderList.getFirst().getOrderId());
        assertEquals(10,orderList.getFirst().getRemainingQuantity());
        assertTrue(book.ordersAtAPrice(190,Side.BUY).isEmpty());
    }
    @Test
    public void idsAndArrivalSequenceNumberIncrementCorrectly(){
        MatchingEngine engine = new MatchingEngine();
        OrderResult result1 = engine.placeLimitOrder(Side.SELL,190,10);
        OrderResult result2 = engine.placeLimitOrder(Side.SELL,190,12);
        OrderBook book = engine.getOrderBook();
        assertEquals(1,result1.orderId());
        assertEquals(2,result2.orderId());
        List<Order> orderList = book.ordersAtAPrice(190,Side.SELL);
        assertEquals(1,orderList.getFirst().getArrivalSequenceNumber());
        assertEquals(2,orderList.get(1).getArrivalSequenceNumber());
    }
    @Test
    public void badOrderBurnsNothing(){
        MatchingEngine engine = new MatchingEngine();
        assertThrows(IllegalArgumentException.class, () -> engine.placeLimitOrder(Side.SELL,0,10));
        OrderResult result = engine.placeLimitOrder(Side.SELL,120,10);
        assertEquals(1,result.orderId());
        OrderBook book = engine.getOrderBook();
        assertEquals(1,book.ordersAtAPrice(120,Side.SELL).getFirst().getArrivalSequenceNumber());
    }

    @Test
    public void buyPricedBelowBestSellRestsWithoutTrading(){
        MatchingEngine engine = new MatchingEngine();
        OrderResult result1 = engine.placeLimitOrder(Side.SELL,190,10);
        OrderResult result2 = engine.placeLimitOrder(Side.SELL,180,12);
        OrderResult result3 = engine.placeLimitOrder(Side.BUY,150,10);
        OrderBook book = engine.getOrderBook();
        List<Order> buyOrderList = book.ordersAtAPrice(150,Side.BUY);
        assertEquals(1, buyOrderList.size());
        assertEquals(3, buyOrderList.getFirst().getOrderId());
        assertEquals(10, buyOrderList.getFirst().getRemainingQuantity());
        assertEquals(3,result3.orderId());
        assertEquals(List.of(),result3.tradeList());
        assertEquals(10,result3.remainingQuantity());
        assertEquals(OrderStatus.NEW,result3.orderStatus());
        List<Order> sellOrderList1 = book.ordersAtAPrice(190,Side.SELL);
        assertEquals(1, sellOrderList1.size());
        assertEquals(1, sellOrderList1.getFirst().getOrderId());
        assertEquals(10, sellOrderList1.getFirst().getRemainingQuantity());
        assertEquals(1,result1.orderId());
        assertEquals(List.of(),result1.tradeList());
        assertEquals(10,result1.remainingQuantity());
        assertEquals(OrderStatus.NEW,result1.orderStatus());
        List<Order> sellOrderList2 = book.ordersAtAPrice(180,Side.SELL);
        assertEquals(1, sellOrderList2.size());
        assertEquals(2, sellOrderList2.getFirst().getOrderId());
        assertEquals(12, sellOrderList2.getFirst().getRemainingQuantity());
        assertEquals(2,result2.orderId());
        assertEquals(List.of(),result2.tradeList());
        assertEquals(12,result2.remainingQuantity());
        assertEquals(OrderStatus.NEW,result2.orderStatus());
        assertEquals(Optional.of(180L),book.bestSellPrice());
        assertEquals(Optional.of(150L),book.bestBuyPrice());
    }

}
