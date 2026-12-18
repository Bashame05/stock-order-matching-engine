package com.makar.engine.book;

import com.makar.engine.enums.CancellationStatus;
import com.makar.engine.enums.Side;
import com.makar.engine.model.CancellationResult;
import com.makar.engine.model.Order;
import com.makar.engine.model.OrderResult;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class CancelOrderTests {
    @Test
    public void cancelOnlyOrderAtAPrice(){
        MatchingEngine engine = new MatchingEngine();
        OrderResult result = engine.placeOrder(Side.BUY,100,10);
        OrderBook book = engine.getOrderBook();
        assertEquals(Optional.of(100L),book.bestBuyPrice());
        CancellationResult cancellationResult = book.cancelOrder(result.orderId());
        assertEquals(Optional.empty(),book.bestBuyPrice());
        assertEquals(List.of(),book.ordersAtAPrice(100,Side.BUY));
        assertEquals(CancellationStatus.CANCELLED,cancellationResult.cancellationStatus());
        assertEquals(10,cancellationResult.remainingQuantity());
    }
    @Test
    public void cancelMiddleOrderAtAPriceLevel(){
        MatchingEngine engine = new MatchingEngine();
        OrderBook book = engine.getOrderBook();
        OrderResult r1 = engine.placeOrder(Side.BUY,100,10);
        OrderResult r2 = engine.placeOrder(Side.BUY,100,10);
        OrderResult r3 = engine.placeOrder(Side.BUY,100,10);
        CancellationResult result = book.cancelOrder(r2.orderId());
        List<Order> orders = book.ordersAtAPrice(100,Side.BUY);
        assertEquals(1L,orders.getFirst().getOrderId());
        assertEquals(3L,orders.getLast().getOrderId());
    }
    @Test
    public void cancelFirstAndLastOfThreeOrdersInAList(){
        MatchingEngine engine = new MatchingEngine();
        OrderBook book = engine.getOrderBook();
        OrderResult r1 = engine.placeOrder(Side.BUY,100,10);
        OrderResult r2 = engine.placeOrder(Side.BUY,100,10);
        OrderResult r3 = engine.placeOrder(Side.BUY,100,10);
        CancellationResult result1 = book.cancelOrder(r1.orderId());
        CancellationResult result2 = book.cancelOrder(r3.orderId());
        List<Order> orders = book.ordersAtAPrice(100,Side.BUY);
        assertEquals(2L,orders.getFirst().getOrderId());
        assertEquals(2L,orders.getFirst().getArrivalSequenceNumber());
    }
    @Test
    public void unknownIdKeepsTheBookUnchanged(){
        MatchingEngine engine = new MatchingEngine();
        OrderBook book = engine.getOrderBook();
        OrderResult r1 = engine.placeOrder(Side.BUY,100,10);
        CancellationResult result1 = book.cancelOrder(125);
        assertEquals(CancellationStatus.NOT_FOUND,result1.cancellationStatus());
        List<Order>  orders = book.ordersAtAPrice(100,Side.BUY);
        assertEquals(1,orders.size());
        assertEquals(Optional.of(100L),book.bestBuyPrice());
    }
    @Test
    public void sameIdTwiceIsNotFound(){
        MatchingEngine engine = new MatchingEngine();
        OrderBook book = engine.getOrderBook();
        OrderResult r1 = engine.placeOrder(Side.BUY,100,10);
        CancellationResult result1 = book.cancelOrder(r1.orderId());
        assertEquals(CancellationStatus.CANCELLED,result1.cancellationStatus());
        CancellationResult result2 = book.cancelOrder(r1.orderId());
        assertEquals(CancellationStatus.NOT_FOUND,result2.cancellationStatus());
    }
    @Test
    public void illegalIdsThrow(){
        MatchingEngine engine = new MatchingEngine();
        OrderBook book = engine.getOrderBook();
        Exception e1 = assertThrows(IllegalArgumentException.class,()->book.cancelOrder(0));
        Exception e2 = assertThrows(IllegalArgumentException.class,()->book.cancelOrder(-1));
        assertEquals("Order id must be greater than zero",e1.getMessage());
        assertEquals("Order id must be greater than zero",e2.getMessage());
    }
}
