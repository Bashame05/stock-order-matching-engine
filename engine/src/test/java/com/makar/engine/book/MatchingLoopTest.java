package com.makar.engine.book;

import com.makar.engine.enums.OrderStatus;
import com.makar.engine.enums.Side;
import com.makar.engine.model.Order;
import com.makar.engine.model.OrderResult;
import com.makar.engine.model.Trade;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class MatchingLoopTest {

    @Test
    public void placeOrderAtExactMatch(){
        MatchingEngine engine = new MatchingEngine();
        OrderResult result1 = engine.placeLimitOrder(Side.SELL,100,10);
        assertEquals(OrderStatus.NEW,result1.orderStatus());
        OrderResult result2 = engine.placeLimitOrder(Side.BUY,100,10);
        assertEquals(OrderStatus.FILLED,result2.orderStatus());
        assertEquals(List.of(new Trade(2,1,100,10)),result2.tradeList());
        assertEquals(2L,result2.orderId());
        assertEquals(0,result2.remainingQuantity());
        assertTrue(engine.getOrderBook().bestBuyPrice().isEmpty());
        assertTrue(engine.getOrderBook().bestSellPrice().isEmpty());
    }

    @Test
    public void incomingOrderSmallerThanRestingOrder(){
        MatchingEngine engine = new MatchingEngine();
        engine.placeLimitOrder(Side.SELL,100,10);
        OrderResult result1 = engine.placeLimitOrder(Side.BUY,100,4);
        assertEquals(OrderStatus.FILLED,result1.orderStatus());
        assertEquals(List.of(new Trade(2,1,100,4)),result1.tradeList());
        OrderBook book = engine.getOrderBook();
        List<Order> orders = book.ordersAtAPrice(100,Side.SELL);
        assertEquals(6,orders.getFirst().getRemainingQuantity());
        assertTrue(engine.getOrderBook().bestBuyPrice().isEmpty());
    }

    @Test
    public void incomingOrderLargerThanRestingOrder(){
        MatchingEngine engine = new MatchingEngine();
        engine.placeLimitOrder(Side.SELL,100,10);
        OrderResult result1 = engine.placeLimitOrder(Side.BUY,100,14);
        assertEquals(OrderStatus.PARTIALLY_FILLED,result1.orderStatus());
        assertEquals(List.of(new Trade(2,1,100,10)),result1.tradeList());
        OrderBook book = engine.getOrderBook();
        List<Order> orders = book.ordersAtAPrice(100,Side.BUY);
        assertEquals(4,orders.getFirst().getRemainingQuantity());
        assertTrue(engine.getOrderBook().bestSellPrice().isEmpty());
    }




    @Test
    public void twoPriceLevelsSweptInOneOrder(){
        MatchingEngine engine = new MatchingEngine();
        OrderResult result1 = engine.placeLimitOrder(Side.SELL,100,10);
        OrderResult result2 = engine.placeLimitOrder(Side.SELL,120,10);
        OrderResult result3 = engine.placeLimitOrder(Side.BUY,130,20);
        assertEquals(OrderStatus.FILLED,result3.orderStatus());
        assertEquals(List.of(new Trade(3,1,100,10),new Trade(3,2,120,10)),
                result3.tradeList());
        assertEquals(0,result3.remainingQuantity());
        OrderBook book = engine.getOrderBook();
        assertTrue(book.ordersAtAPrice(100,Side.SELL).isEmpty());
        assertTrue(book.ordersAtAPrice(120,Side.SELL).isEmpty());
    }

    @Test
    public void forTwoSellsAtOnePriceEarlierSellTradesFirst(){
        MatchingEngine engine = new MatchingEngine();
        OrderResult result1 = engine.placeLimitOrder(Side.SELL,100,10);
        OrderResult result2 = engine.placeLimitOrder(Side.SELL,100,10);
        OrderResult result3 = engine.placeLimitOrder(Side.BUY,130,20);
        assertEquals(List.of(new Trade(3,1,100,10),new Trade(3,2,100,10)),
                result3.tradeList());
        OrderBook book = engine.getOrderBook();
        assertTrue(book.ordersAtAPrice(100,Side.SELL).isEmpty());
    }
    @Test
    public void buyOneBelowTheBestSellDoesntTrade(){
        MatchingEngine engine = new MatchingEngine();
        OrderResult result1 = engine.placeLimitOrder(Side.SELL,100,10);
        OrderResult result2 = engine.placeLimitOrder(Side.BUY,99,10);
        assertEquals(new OrderResult(2,List.of(),10,OrderStatus.NEW),result2);
        assertEquals(Optional.of(100L),engine.getOrderBook().bestSellPrice());
    }
    @Test
    public void sellExactMatchFillsBothOrders() {
        MatchingEngine engine = new MatchingEngine();
        engine.placeLimitOrder(Side.BUY, 100, 10);                       // id 1
        OrderResult result = engine.placeLimitOrder(Side.SELL, 100, 10); // id 2
        assertEquals(OrderStatus.FILLED, result.orderStatus());
        assertEquals(List.of(new Trade(1, 2, 100, 10)), result.tradeList());
        assertEquals(0, result.remainingQuantity());
        OrderBook book = engine.getOrderBook();
        assertEquals(Optional.empty(), book.bestBuyPrice());
        assertEquals(Optional.empty(), book.bestSellPrice());
    }

    @Test
    public void sellTradesAtTheRestingBuyPrice() { // scenario C
        MatchingEngine engine = new MatchingEngine();
        engine.placeLimitOrder(Side.BUY, 101, 5);                        // id 1
        engine.placeLimitOrder(Side.BUY, 100, 12);                       // id 2
        engine.placeLimitOrder(Side.BUY, 99, 5);                         // id 3
        OrderResult result = engine.placeLimitOrder(Side.SELL, 100, 4);  // id 4
        assertEquals(OrderStatus.FILLED, result.orderStatus());
        assertEquals(List.of(new Trade(1, 4, 101, 4)), result.tradeList());
        OrderBook book = engine.getOrderBook();
        assertEquals(Optional.of(101L), book.bestBuyPrice());
        assertEquals(1, book.ordersAtAPrice(101, Side.BUY).getFirst().getRemainingQuantity());
        assertEquals(12, book.ordersAtAPrice(100, Side.BUY).getFirst().getRemainingQuantity());
        assertTrue(book.ordersAtAPrice(100, Side.SELL).isEmpty());
    }

    @Test
    public void incomingSellSmallerThanRestingBuy() {
        MatchingEngine engine = new MatchingEngine();
        engine.placeLimitOrder(Side.BUY, 100, 10);                       // id 1
        OrderResult result = engine.placeLimitOrder(Side.SELL, 100, 4);  // id 2
        assertEquals(OrderStatus.FILLED, result.orderStatus());
        assertEquals(List.of(new Trade(1, 2, 100, 4)), result.tradeList());
        assertEquals(0, result.remainingQuantity());
        OrderBook book = engine.getOrderBook();
        assertEquals(6, book.ordersAtAPrice(100, Side.BUY).getFirst().getRemainingQuantity());
        assertTrue(book.ordersAtAPrice(100, Side.SELL).isEmpty());
    }

    @Test
    public void incomingSellLargerThanRestingBuy() {
        MatchingEngine engine = new MatchingEngine();
        engine.placeLimitOrder(Side.BUY, 100, 5);                        // id 1
        OrderResult result = engine.placeLimitOrder(Side.SELL, 100, 9);  // id 2
        assertEquals(OrderStatus.PARTIALLY_FILLED, result.orderStatus());
        assertEquals(List.of(new Trade(1, 2, 100, 5)), result.tradeList());
        assertEquals(4, result.remainingQuantity());
        OrderBook book = engine.getOrderBook();
        assertEquals(Optional.empty(), book.bestBuyPrice());
        List<Order> sells = book.ordersAtAPrice(100, Side.SELL);
        assertEquals(1, sells.size());
        assertEquals(2L, sells.getFirst().getOrderId());
        assertEquals(4, sells.getFirst().getRemainingQuantity());
    }

    @Test
    public void sellSweepsBuyLevelsHighestPriceFirst() {
        MatchingEngine engine = new MatchingEngine();
        engine.placeLimitOrder(Side.BUY, 100, 10);                       // id 1
        engine.placeLimitOrder(Side.BUY, 101, 10);                       // id 2
        OrderResult result = engine.placeLimitOrder(Side.SELL, 99, 20); // id 3
        assertEquals(OrderStatus.FILLED, result.orderStatus());
        assertEquals(List.of(new Trade(2, 3, 101, 10), new Trade(1, 3, 100, 10)),
                result.tradeList());
        assertEquals(0, result.remainingQuantity());
        assertEquals(Optional.empty(), engine.getOrderBook().bestBuyPrice());
    }

    @Test
    public void sellAboveBestBuyDoesNotTrade() {
        MatchingEngine engine = new MatchingEngine();
        engine.placeLimitOrder(Side.BUY, 100, 10);                        // id 1
        OrderResult result = engine.placeLimitOrder(Side.SELL, 101, 10);  // id 2
        assertEquals(new OrderResult(2, List.of(), 10, OrderStatus.NEW), result);
        OrderBook book = engine.getOrderBook();
        assertEquals(Optional.of(100L), book.bestBuyPrice());
        assertEquals(Optional.of(101L), book.bestSellPrice());
    }

    @Test
    public void earlierBuyTradesFirstAtSamePrice() {
        MatchingEngine engine = new MatchingEngine();
        engine.placeLimitOrder(Side.BUY, 100, 10);                       // id 1
        engine.placeLimitOrder(Side.BUY, 100, 10);                       // id 2
        OrderResult result = engine.placeLimitOrder(Side.SELL, 90, 20); // id 3
        assertEquals(List.of(new Trade(1, 3, 100, 10), new Trade(2, 3, 100, 10)),
                result.tradeList());
        assertTrue(engine.getOrderBook().ordersAtAPrice(100, Side.BUY).isEmpty());
    }

    @Test
    public void laterSellIsUntouchedWhenOnlyTheFirstIsTaken() {
        MatchingEngine engine = new MatchingEngine();
        engine.placeLimitOrder(Side.SELL, 100, 10);                      // id 1
        engine.placeLimitOrder(Side.SELL, 100, 10);                      // id 2
        OrderResult result = engine.placeLimitOrder(Side.BUY, 100, 10);  // id 3
        assertEquals(List.of(new Trade(3, 1, 100, 10)), result.tradeList());
        List<Order> sells = engine.getOrderBook().ordersAtAPrice(100, Side.SELL);
        assertEquals(1, sells.size());
        assertEquals(2L, sells.getFirst().getOrderId());
        assertEquals(10, sells.getFirst().getRemainingQuantity());
    }

    @Test
    public void buySweepWithLeftoverRestsTheRest() {
        MatchingEngine engine = new MatchingEngine();
        engine.placeLimitOrder(Side.SELL, 100, 5);                       // id 1
        engine.placeLimitOrder(Side.SELL, 101, 5);                       // id 2
        OrderResult result = engine.placeLimitOrder(Side.BUY, 130, 14);  // id 3
        assertEquals(OrderStatus.PARTIALLY_FILLED, result.orderStatus());
        assertEquals(List.of(new Trade(3, 1, 100, 5), new Trade(3, 2, 101, 5)),
                result.tradeList());
        assertEquals(4, result.remainingQuantity());
        OrderBook book = engine.getOrderBook();
        assertEquals(Optional.empty(), book.bestSellPrice());
        List<Order> buys = book.ordersAtAPrice(130, Side.BUY);
        assertEquals(1, buys.size());
        assertEquals(3L, buys.getFirst().getOrderId());
        assertEquals(4, buys.getFirst().getRemainingQuantity());
    }

    @Test
    public void scenarioBLeavesTheSecondRestingOrderPartlyUsed() {
        MatchingEngine engine = new MatchingEngine();
        engine.placeLimitOrder(Side.SELL, 102, 8);                       // id 1
        engine.placeLimitOrder(Side.SELL, 103, 10);                      // id 2
        OrderResult result = engine.placeLimitOrder(Side.BUY, 103, 12);  // id 3
        assertEquals(OrderStatus.FILLED, result.orderStatus());
        assertEquals(List.of(new Trade(3, 1, 102, 8), new Trade(3, 2, 103, 4)),
                result.tradeList());
        assertEquals(0, result.remainingQuantity());
        OrderBook book = engine.getOrderBook();
        assertTrue(book.ordersAtAPrice(102, Side.SELL).isEmpty());
        assertEquals(6, book.ordersAtAPrice(103, Side.SELL).getFirst().getRemainingQuantity());
        assertEquals(Optional.of(103L), book.bestSellPrice());
    }

    @Test
    public void partlyFilledRestingOrderKeepsItsPlaceInLine() {
        MatchingEngine engine = new MatchingEngine();
        engine.placeLimitOrder(Side.SELL, 100, 10);                      // id 1
        OrderResult r2 = engine.placeLimitOrder(Side.BUY, 100, 4);       // id 2
        OrderResult r3 = engine.placeLimitOrder(Side.BUY, 100, 4);       // id 3
        OrderResult r4 = engine.placeLimitOrder(Side.BUY, 100, 5);       // id 4
        assertEquals(List.of(new Trade(2, 1, 100, 4)), r2.tradeList());
        assertEquals(List.of(new Trade(3, 1, 100, 4)), r3.tradeList());
        assertEquals(List.of(new Trade(4, 1, 100, 2)), r4.tradeList());
        assertEquals(OrderStatus.PARTIALLY_FILLED, r4.orderStatus());
        assertEquals(3, r4.remainingQuantity());
        OrderBook book = engine.getOrderBook();
        assertTrue(book.ordersAtAPrice(100, Side.SELL).isEmpty());
        List<Order> buys = book.ordersAtAPrice(100, Side.BUY);
        assertEquals(1, buys.size());
        assertEquals(4L, buys.getFirst().getOrderId());
        assertEquals(3, buys.getFirst().getRemainingQuantity());
    }

    @Test
    public void idsAndArrivalNumbersAdvanceEvenWhenOrdersTradeAway() {
        MatchingEngine engine = new MatchingEngine();
        engine.placeLimitOrder(Side.SELL, 100, 10);                      // id 1
        engine.placeLimitOrder(Side.BUY, 100, 10);                       // id 2, trades away
        OrderResult result = engine.placeLimitOrder(Side.SELL, 100, 5);  // id 3, rests
        assertEquals(3, result.orderId());
        Order resting = engine.getOrderBook().ordersAtAPrice(100, Side.SELL).getFirst();
        assertEquals(3L, resting.getOrderId());
        assertEquals(3L, resting.getArrivalSequenceNumber());
    }

}
