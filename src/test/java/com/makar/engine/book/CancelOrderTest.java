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

public class CancelOrderTest {
    @Test
    public void cancelOnlyOrderAtAPrice(){
        MatchingEngine engine = new MatchingEngine();
        OrderResult result = engine.placeLimitOrder(Side.BUY,100,10);
        OrderBook book = engine.getOrderBook();
        assertEquals(Optional.of(100L),book.bestBuyPrice());
        CancellationResult cancellationResult = engine.cancelOrder(result.orderId());
        assertEquals(Optional.empty(),book.bestBuyPrice());
        assertEquals(List.of(),book.ordersAtAPrice(100,Side.BUY));
        assertEquals(CancellationStatus.CANCELLED,cancellationResult.cancellationStatus());
        assertEquals(10,cancellationResult.cancelledQuantity());
        assertEquals(1L,cancellationResult.orderId());
        assertEquals(10,cancellationResult.originalQuantity());
    }
    @Test
    public void cancelMiddleOrderAtAPriceLevel(){
        MatchingEngine engine = new MatchingEngine();
        OrderBook book = engine.getOrderBook();
        OrderResult r1 = engine.placeLimitOrder(Side.BUY,100,10);
        OrderResult r2 = engine.placeLimitOrder(Side.BUY,100,10);
        OrderResult r3 = engine.placeLimitOrder(Side.BUY,100,10);
        CancellationResult result = engine.cancelOrder(r2.orderId());
        List<Order> orders = book.ordersAtAPrice(100,Side.BUY);
        assertEquals(2,orders.size());
        assertEquals(1L,orders.getFirst().getOrderId());
        assertEquals(3L,orders.getLast().getOrderId());
    }
    @Test
    public void cancelFirstAndLastOfThreeOrdersInAList(){
        MatchingEngine engine = new MatchingEngine();
        OrderBook book = engine.getOrderBook();
        OrderResult r1 = engine.placeLimitOrder(Side.BUY,100,10);
        OrderResult r2 = engine.placeLimitOrder(Side.BUY,100,10);
        OrderResult r3 = engine.placeLimitOrder(Side.BUY,100,10);
        CancellationResult result1 = engine.cancelOrder(r1.orderId());
        CancellationResult result2 = engine.cancelOrder(r3.orderId());
        List<Order> orders = book.ordersAtAPrice(100,Side.BUY);
        assertEquals(1,orders.size());
        assertEquals(2L,orders.getFirst().getOrderId());
    }
    @Test
    public void unknownIdKeepsTheBookUnchanged(){
        MatchingEngine engine = new MatchingEngine();
        OrderBook book = engine.getOrderBook();
        OrderResult r1 = engine.placeLimitOrder(Side.BUY,100,10);
        CancellationResult result1 = engine.cancelOrder(125);
        assertEquals(CancellationStatus.NOT_FOUND,result1.cancellationStatus());
        assertEquals(125,result1.orderId());
        assertEquals(0,result1.originalQuantity());
        assertEquals(0,result1.cancelledQuantity());
        List<Order>  orders = book.ordersAtAPrice(100,Side.BUY);
        assertEquals(1,orders.size());
        assertEquals(Optional.of(100L),book.bestBuyPrice());
    }
    @Test
    public void sameIdTwiceIsNotFound(){
        MatchingEngine engine = new MatchingEngine();
        OrderBook book = engine.getOrderBook();
        OrderResult r1 = engine.placeLimitOrder(Side.BUY,100,10);
        CancellationResult result1 = engine.cancelOrder(r1.orderId());
        assertEquals(CancellationStatus.CANCELLED,result1.cancellationStatus());
        CancellationResult result2 = engine.cancelOrder(r1.orderId());
        assertEquals(CancellationStatus.NOT_FOUND,result2.cancellationStatus());
    }
    @Test
    public void illegalIdsThrow(){
        MatchingEngine engine = new MatchingEngine();
        Exception e1 = assertThrows(IllegalArgumentException.class,()->engine.cancelOrder(0));
        Exception e2 = assertThrows(IllegalArgumentException.class,()->engine.cancelOrder(-1));
        assertEquals("Order id must be greater than zero",e1.getMessage());
        assertEquals("Order id must be greater than zero",e2.getMessage());
    }
    @Test
    public void orderThatTradedAwayCannotBeCancelled(){
        MatchingEngine engine = new MatchingEngine();
        OrderResult sell = engine.placeLimitOrder(Side.SELL,100,10);      // id 1, rests
        OrderResult buy = engine.placeLimitOrder(Side.BUY,100,10);        // id 2, fills the sell
        assertEquals(List.of(new Trade(2,1,100,10)),buy.tradeList());
        CancellationResult resting = engine.cancelOrder(sell.orderId());
        assertEquals(CancellationStatus.NOT_FOUND,resting.cancellationStatus());
        assertEquals(1L,resting.orderId());
        assertEquals(0,resting.originalQuantity());
        assertEquals(0,resting.cancelledQuantity());
        CancellationResult incoming = engine.cancelOrder(buy.orderId());
        assertEquals(CancellationStatus.NOT_FOUND,incoming.cancellationStatus());
        assertEquals(Optional.empty(),engine.getOrderBook().bestSellPrice());
        assertEquals(Optional.empty(),engine.getOrderBook().bestBuyPrice());
    }

    @Test
    public void cancelledOrderIsNotMatched(){
        MatchingEngine engine = new MatchingEngine();
        OrderResult sell = engine.placeLimitOrder(Side.SELL,100,10);      // id 1
        CancellationResult cancelled = engine.cancelOrder(sell.orderId());
        assertEquals(CancellationStatus.CANCELLED,cancelled.cancellationStatus());
        OrderResult buy = engine.placeLimitOrder(Side.BUY,100,10);        // id 2
        assertEquals(List.of(),buy.tradeList());
        assertEquals(OrderStatus.NEW,buy.orderStatus());
        assertEquals(10,buy.remainingQuantity());
        OrderBook book = engine.getOrderBook();
        assertEquals(Optional.empty(),book.bestSellPrice());
        assertEquals(1,book.ordersAtAPrice(100,Side.BUY).size());
    }

    @Test
    public void cancelingAPartlyFilledOrderCancelsOnlyTheRemainder(){
        MatchingEngine engine = new MatchingEngine();
        OrderResult sell = engine.placeLimitOrder(Side.SELL,100,10);      // id 1
        OrderResult buy = engine.placeLimitOrder(Side.BUY,100,4);         // id 2, takes 4 of the 10
        assertEquals(List.of(new Trade(2,1,100,4)),buy.tradeList());
        CancellationResult result = engine.cancelOrder(sell.orderId());
        assertEquals(CancellationStatus.CANCELLED,result.cancellationStatus());
        assertEquals(1L,result.orderId());
        assertEquals(10,result.originalQuantity());
        assertEquals(6,result.cancelledQuantity());
        assertEquals(Optional.empty(),engine.getOrderBook().bestSellPrice());
        assertEquals(CancellationStatus.NOT_FOUND,engine.cancelOrder(sell.orderId()).cancellationStatus());
    }
}
