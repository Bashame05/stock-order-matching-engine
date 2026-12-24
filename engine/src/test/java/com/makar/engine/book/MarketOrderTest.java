package com.makar.engine.book;

import com.makar.engine.enums.CancellationStatus;
import com.makar.engine.enums.OrderStatus;
import com.makar.engine.enums.Side;
import com.makar.engine.model.CancellationResult;
import com.makar.engine.model.Order;
import com.makar.engine.model.OrderResult;
import com.makar.engine.model.Trade;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class MarketOrderTest {
    @Test
    public void marketBuyOnEmptyBook(){
        MatchingEngine matchingEngine = new MatchingEngine();
        OrderResult result = matchingEngine.placeMarketOrder(Side.BUY,10);
        assertEquals(1L,result.orderId());
        assertEquals(List.of(),result.tradeList());
        assertEquals(10,result.remainingQuantity());
        assertEquals(OrderStatus.DROPPED,result.orderStatus());
    }
    @Test
    public void marketSellOnEmptyBook(){
        MatchingEngine matchingEngine = new MatchingEngine();
        OrderResult result = matchingEngine.placeMarketOrder(Side.SELL,10);
        assertEquals(1L,result.orderId());
        assertEquals(List.of(),result.tradeList());
        assertEquals(10,result.remainingQuantity());
        assertEquals(OrderStatus.DROPPED,result.orderStatus());
    }
    @Test
    public void marketOrderExactMatch(){
        MatchingEngine matchingEngine = new MatchingEngine();
        matchingEngine.placeLimitOrder(Side.BUY,100,10);
        OrderResult result = matchingEngine.placeMarketOrder(Side.SELL,10);
        assertEquals(2L,result.orderId());
        assertEquals(List.of(new Trade(1,2,100,10)),result.tradeList());
        assertEquals(0,result.remainingQuantity());
        assertEquals(OrderStatus.FILLED,result.orderStatus());
    }
    @Test
    public void marketOrderSmallerThanRestingOrder(){
        MatchingEngine matchingEngine = new MatchingEngine();
        matchingEngine.placeLimitOrder(Side.BUY,100,10);
        OrderResult result = matchingEngine.placeMarketOrder(Side.SELL,5);
        assertEquals(2L,result.orderId());
        assertEquals(List.of(new Trade(1,2,100,5)),result.tradeList());
        assertEquals(0,result.remainingQuantity());
        assertEquals(OrderStatus.FILLED,result.orderStatus());
        OrderBook book = matchingEngine.getOrderBook();
        List<Order> orders = book.ordersAtAPrice(100,Side.BUY);
        assertEquals(5,orders.getFirst().getRemainingQuantity());
    }
    @Test
    public void marketOrderBiggerThanRestingOrder(){
        MatchingEngine matchingEngine = new MatchingEngine();
        matchingEngine.placeLimitOrder(Side.BUY,100,5);
        OrderResult result = matchingEngine.placeMarketOrder(Side.SELL,10);
        assertEquals(2L,result.orderId());
        assertEquals(List.of(new Trade(1,2,100,5)),result.tradeList());
        assertEquals(5,result.remainingQuantity());
        assertEquals(OrderStatus.DROPPED,result.orderStatus());
        OrderBook book = matchingEngine.getOrderBook();
        assertEquals(Optional.empty(),book.bestBuyPrice());
    }
    @Test
    public void marketOrderSweepsTwoLevels(){
        MatchingEngine matchingEngine = new MatchingEngine();
        matchingEngine.placeLimitOrder(Side.BUY,100,5);
        matchingEngine.placeLimitOrder(Side.BUY,101,5);
        OrderResult result = matchingEngine.placeMarketOrder(Side.SELL,10);
        assertEquals(3L,result.orderId());
        assertEquals(List.of(new Trade(2,3,101,5),
                new Trade(1,3,100,5)),result.tradeList());
        assertEquals(0,result.remainingQuantity());
        assertEquals(OrderStatus.FILLED,result.orderStatus());
    }
    @Test
    public void marketOrderSweepsTwoLevelsAndRemainingIsDropped(){
        MatchingEngine matchingEngine = new MatchingEngine();
        matchingEngine.placeLimitOrder(Side.BUY,100,5);
        matchingEngine.placeLimitOrder(Side.BUY,101,5);
        OrderResult result = matchingEngine.placeMarketOrder(Side.SELL,15);
        assertEquals(3L,result.orderId());
        assertEquals(List.of(new Trade(2,3,101,5),
                new Trade(1,3,100,5)),result.tradeList());
        assertEquals(5,result.remainingQuantity());
        assertEquals(OrderStatus.DROPPED,result.orderStatus());
    }
    @Test
    public void samePriceTimePriorityForMarketOrderTrades(){
        MatchingEngine matchingEngine = new MatchingEngine();
        matchingEngine.placeLimitOrder(Side.BUY,100,5);
        matchingEngine.placeLimitOrder(Side.BUY,100,5);
        OrderResult result = matchingEngine.placeMarketOrder(Side.SELL,5);
        assertEquals(3L,result.orderId());
        assertEquals(List.of(new Trade(1,3,100,5)),result.tradeList());
        assertEquals(0,result.remainingQuantity());
        assertEquals(OrderStatus.FILLED,result.orderStatus());
    }
    @Test
    public void droppedMarketOrderIsNotInTheBook() {
        MatchingEngine matchingEngine = new MatchingEngine();
        matchingEngine.placeLimitOrder(Side.BUY, 100, 5);
        matchingEngine.placeMarketOrder(Side.SELL, 10);

        CancellationResult cancel = matchingEngine.cancelOrder(2);

        assertEquals(2L, cancel.orderId());
        assertEquals(CancellationStatus.NOT_FOUND, cancel.cancellationStatus());
        assertEquals(0, cancel.originalQuantity());
        assertEquals(0, cancel.cancelledQuantity());

        // ids were burned by the dropped order
        OrderResult next = matchingEngine.placeLimitOrder(Side.BUY, 90, 5);
        assertEquals(3L, next.orderId());
    }

    @Test
    public void marketOrderWithZeroQuantityThrowsAndBurnsNoIds() {
        MatchingEngine matchingEngine = new MatchingEngine();

        assertThrows(IllegalArgumentException.class,
                () -> matchingEngine.placeMarketOrder(Side.SELL, 0));

        OrderResult result = matchingEngine.placeMarketOrder(Side.SELL, 10);
        assertEquals(1L, result.orderId());
    }

    @Test
    public void marketOrderTradesEvenWhenRestingPriceIsVeryHigh() {
        MatchingEngine matchingEngine = new MatchingEngine();
        matchingEngine.placeLimitOrder(Side.SELL, 1000000, 5);

        OrderResult result = matchingEngine.placeMarketOrder(Side.BUY, 5);

        assertEquals(2L, result.orderId());
        assertEquals(List.of(new Trade(2, 1, 1000000, 5)), result.tradeList());
        assertEquals(0, result.remainingQuantity());
        assertEquals(OrderStatus.FILLED, result.orderStatus());
    }
}
