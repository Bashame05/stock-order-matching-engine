package com.makar.engine.book;

import com.makar.engine.enums.OrderType;
import com.makar.engine.enums.Side;
import com.makar.engine.model.Order;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class OrderBookTest {

    @Test
    public void restingBuyLandsAtItsPrice() {
        Order order = new Order(
                1, OrderType.LIMIT,
                Side.BUY,
                200,
                10,
                1

        );
        OrderBook book = new OrderBook();
        book.restOrder(order);
        List<Order> orderList = book.ordersAtAPrice(order.getOrderPrice(), order.getOrderSide());
        assertEquals(List.of(order), orderList);
        assertTrue(book.ordersAtAPrice(order.getOrderPrice(), Side.SELL).isEmpty());
    }

    @Test
    public void restingSellLandsAtItsPrice() {
        Order order = new Order(
                1, OrderType.LIMIT,
                Side.SELL,
                200,
                10,
                1

        );
        OrderBook book = new OrderBook();
        book.restOrder(order);
        List<Order> orderList = book.ordersAtAPrice(order.getOrderPrice(), order.getOrderSide());
        assertEquals(List.of(order), orderList);
        assertTrue(book.ordersAtAPrice(order.getOrderPrice(), Side.BUY).isEmpty());
    }

    @Test
    public void twoOrdersAtSamePriceKeepArrivalOrderOnSellSide() {
        Order order1 = new Order(
                1, OrderType.LIMIT,
                Side.SELL,
                200,
                10,
                1

        );
        Order order2 = new Order(
                2, OrderType.LIMIT,
                Side.SELL,
                200,
                10,
                2

        );
        OrderBook book = new OrderBook();
        book.restOrder(order1);
        book.restOrder(order2);
        List<Order> orders = book.ordersAtAPrice(order1.getOrderPrice(), order1.getOrderSide());
        assertEquals(List.of(order1, order2), orders);
    }

    @Test
    public void twoOrdersAtSamePriceKeepArrivalOrderOnBuySide() {
        Order order1 = new Order(
                1, OrderType.LIMIT,
                Side.BUY,
                200,
                10,
                1

        );
        Order order2 = new Order(
                2, OrderType.LIMIT,
                Side.BUY,
                200,
                10,
                2

        );
        OrderBook book = new OrderBook();
        book.restOrder(order1);
        book.restOrder(order2);
        List<Order> orders = book.ordersAtAPrice(order1.getOrderPrice(), order1.getOrderSide());
        assertEquals(List.of(order1, order2), orders);
    }

    @Test
    public void differentPricesMakeDifferentLevelsOnSellSide() {
        Order order1 = new Order(
                1, OrderType.LIMIT,
                Side.SELL,
                200,
                10,
                1

        );
        Order order2 = new Order(
                2, OrderType.LIMIT,
                Side.SELL,
                300,
                10,
                2

        );
        Order order3 = new Order(
                3, OrderType.LIMIT,
                Side.SELL,
                95,
                10,
                3

        );
        OrderBook book = new OrderBook();
        book.restOrder(order1);
        book.restOrder(order2);
        book.restOrder(order3);
        assertEquals(List.of(order1), book.ordersAtAPrice(order1.getOrderPrice(), order1.getOrderSide()));
        assertEquals(List.of(order2), book.ordersAtAPrice(order2.getOrderPrice(), order2.getOrderSide()));
        assertEquals(List.of(order3), book.ordersAtAPrice(order3.getOrderPrice(), order3.getOrderSide()));
        assertEquals(Optional.of(95L), book.bestSellPrice());
        assertTrue(book.bestBuyPrice().isEmpty());
    }

    @Test
    public void differentPricesMakeDifferentLevelsOnBuySide() {
        Order order1 = new Order(
                1, OrderType.LIMIT,
                Side.BUY,
                200,
                10,
                1

        );
        Order order2 = new Order(
                2, OrderType.LIMIT,
                Side.BUY,
                300,
                10,
                2

        );
        Order order3 = new Order(
                3, OrderType.LIMIT,
                Side.BUY,
                95,
                10,
                3

        );
        OrderBook book = new OrderBook();
        book.restOrder(order1);
        book.restOrder(order2);
        book.restOrder(order3);
        assertEquals(List.of(order1), book.ordersAtAPrice(order1.getOrderPrice(), order1.getOrderSide()));
        assertEquals(List.of(order2), book.ordersAtAPrice(order2.getOrderPrice(), order2.getOrderSide()));
        assertEquals(List.of(order3), book.ordersAtAPrice(order3.getOrderPrice(), order3.getOrderSide()));
        assertEquals(Optional.of(300L), book.bestBuyPrice());
        assertTrue(book.bestSellPrice().isEmpty());
    }

    @Test
    public void partlyFilledOrderRestsWithRemainingQuantityOnBuyAndSellSide() {
        Order order1 = new Order(
                1, OrderType.LIMIT,
                Side.SELL,
                200,
                10,
                1

        );
        Order order2 = new Order(
                2, OrderType.LIMIT,
                Side.BUY,
                100,
                10,
                1

        );
        OrderBook book = new OrderBook();
        book.restOrder(order1);
        book.restOrder(order2);
        order1.fill(5);
        order2.fill(5);
        assertEquals(5
                , book.ordersAtAPrice(order1.getOrderPrice(), order1.getOrderSide()).getFirst().getRemainingQuantity());
        assertEquals(5
                , book.ordersAtAPrice(order2.getOrderPrice(), order2.getOrderSide()).getFirst().getRemainingQuantity());
        assertFalse(order1.isFilled());
        assertFalse(order2.isFilled());
    }

    @Test
    public void nullAndFilledOrderIsRejected(){
        Order order1 = new Order(1, OrderType.LIMIT,
                Side.SELL,
                200,
                10,
                1
        );
        order1.fill(10);
        OrderBook book = new OrderBook();
        assertThrows(IllegalArgumentException.class, () -> book.restOrder(order1));
        NullPointerException exception = assertThrows(NullPointerException.class, () -> book.restOrder(null));
        assertEquals("Order cannot be null",exception.getMessage());
    }
    @Test
    public void rejectedOrderLeavesTheBookUnchanged(){
        Order order1 = new Order(
                1, OrderType.LIMIT,
                Side.SELL,
                200,
                10,
                1
        );
        Order order2 = new Order(
                2, OrderType.LIMIT,
                Side.SELL,
                200,
                10,
                2
        );
        order2.fill(10);
        OrderBook book = new OrderBook();
        book.restOrder(order1);
        assertThrows(NullPointerException.class, () -> book.restOrder(null));
        assertThrows(IllegalArgumentException.class, () -> book.restOrder(order2));
        assertEquals(List.of(order1), book.ordersAtAPrice(order1.getOrderPrice(), order1.getOrderSide()));
        assertTrue(book.ordersAtAPrice(order1.getOrderPrice(), Side.BUY).isEmpty());
    }
    @Test
    public void emptyBookHasNoBestBuyOrSell(){
        OrderBook book = new OrderBook();
        assertFalse(book.bestBuyPrice().isPresent());
        assertFalse(book.bestSellPrice().isPresent());
    }
    @Test
    public void ordersAtPriceReturnsAnEmptyListForAPriceWithNoOrders(){
        OrderBook book = new OrderBook();
        assertTrue(book.ordersAtAPrice(100, Side.SELL).isEmpty());
        assertTrue(book.ordersAtAPrice(100, Side.BUY).isEmpty());
    }
    @Test
    public void changingReturnedListDoesntChangeTheOriginalBook(){
        Order order1 = new Order(
                1, OrderType.LIMIT,
                Side.SELL,
                200,
                10,
                1
        );
        Order order2 = new Order(
                2, OrderType.LIMIT,
                Side.SELL,
                200,
                10,
                2
        );
        OrderBook book = new OrderBook();
        book.restOrder(order1);
        book.restOrder(order2);
        List<Order> orders = book.ordersAtAPrice(200, Side.SELL);
        assertThrows(UnsupportedOperationException.class,()->orders.remove(order1));
        assertEquals(List.of(order1,order2), book.ordersAtAPrice(200, Side.SELL));
    }
    private Order newOrder(long id, Side side, long price) {
        return new Order(id, OrderType.LIMIT, side, price, 10, id);
    }

    @Test
    public void peekOnEmptySideReturnsEmpty() {
        OrderBook book = new OrderBook();
        assertEquals(Optional.empty(), book.peekFirstOrderAtBestPrice(Side.BUY));
        assertEquals(Optional.empty(), book.peekFirstOrderAtBestPrice(Side.SELL));
    }

    @Test
    public void peekBuyReturnsOrderAtHighestPrice() {
        OrderBook book = new OrderBook();
        Order o1 = newOrder(1, Side.BUY, 100);
        Order o2 = newOrder(2, Side.BUY, 102);
        Order o3 = newOrder(3, Side.BUY, 101);
        book.restOrder(o1);
        book.restOrder(o2);
        book.restOrder(o3);
        assertEquals(Optional.of(o2), book.peekFirstOrderAtBestPrice(Side.BUY));
    }

    @Test
    public void peekSellReturnsOrderAtLowestPrice() {
        OrderBook book = new OrderBook();
        Order o1 = newOrder(1, Side.SELL, 102);
        Order o2 = newOrder(2, Side.SELL, 100);
        Order o3 = newOrder(3, Side.SELL, 101);
        book.restOrder(o1);
        book.restOrder(o2);
        book.restOrder(o3);
        assertEquals(Optional.of(o2), book.peekFirstOrderAtBestPrice(Side.SELL));
    }

    @Test
    public void peekReturnsEarliestOrderAtBestPrice() {
        OrderBook book = new OrderBook();
        Order first = newOrder(1, Side.BUY, 100);
        Order second = newOrder(2, Side.BUY, 100);
        book.restOrder(first);
        book.restOrder(second);
        assertEquals(Optional.of(first), book.peekFirstOrderAtBestPrice(Side.BUY));
    }

    @Test
    public void peekDoesNotRemoveAnything() {
        OrderBook book = new OrderBook();
        Order first = newOrder(1, Side.BUY, 100);
        Order second = newOrder(2, Side.BUY, 100);
        book.restOrder(first);
        book.restOrder(second);
        book.peekFirstOrderAtBestPrice(Side.BUY);
        assertEquals(Optional.of(first), book.peekFirstOrderAtBestPrice(Side.BUY));
        assertEquals(List.of(first, second), book.ordersAtAPrice(100, Side.BUY));
    }

    @Test
    public void peekOnlyLooksAtTheGivenSide() {
        OrderBook book = new OrderBook();
        Order buy = newOrder(1, Side.BUY, 100);
        Order sell = newOrder(2, Side.SELL, 200);
        book.restOrder(buy);
        book.restOrder(sell);
        assertEquals(Optional.of(buy), book.peekFirstOrderAtBestPrice(Side.BUY));
        assertEquals(Optional.of(sell), book.peekFirstOrderAtBestPrice(Side.SELL));
    }

    @Test
    public void peekReturnsTheLiveOrder() {
        OrderBook book = new OrderBook();
        Order order = newOrder(1, Side.SELL, 100);
        book.restOrder(order);
        book.peekFirstOrderAtBestPrice(Side.SELL).get().fill(4);
        assertEquals(6, book.ordersAtAPrice(100, Side.SELL).getFirst().getRemainingQuantity());
    }

    @Test
    public void peekWithNullSideThrows() {
        OrderBook book = new OrderBook();
        NullPointerException ex = assertThrows(NullPointerException.class,
                () -> book.peekFirstOrderAtBestPrice(null));
        assertEquals("Side cannot be null", ex.getMessage());
    }

    @Test
    public void onlyRemovesTheFirstOrderAndNextBecomesFirst(){
        OrderBook book = new OrderBook();
        Order first = newOrder(1,Side.BUY, 100);
        Order second = newOrder(2,Side.BUY,100);
        book.restOrder(first);
        book.restOrder(second);
        assertEquals(1,book.removeFirstOrderAtBestPrice(Side.BUY));
        assertEquals(Optional.of(second),book.peekFirstOrderAtBestPrice(Side.BUY));
        assertEquals(List.of(second),book.ordersAtAPrice(100, Side.BUY));
    }
    @Test
    public void removingTheLastOrderAtAPriceRemovesThePriceLevel(){
        OrderBook book = new OrderBook();
        Order first = newOrder(1,Side.BUY, 100);
        Order second = newOrder(2,Side.BUY, 99);
        book.restOrder(first);
        book.restOrder(second);
        assertEquals(1,book.removeFirstOrderAtBestPrice(Side.BUY));
        assertEquals(Optional.of(99L),book.bestBuyPrice());
        assertEquals(2,book.removeFirstOrderAtBestPrice(Side.BUY));
        assertEquals(Optional.empty(),book.bestBuyPrice());
        assertEquals(List.of(),book.ordersAtAPrice(100, Side.BUY));
    }
    @Test
    public void removeOnlyAffectsTheIntendedSide(){
        OrderBook book = new OrderBook();
        Order first = newOrder(1,Side.BUY, 100);
        Order second = newOrder(2,Side.SELL, 200);
        book.restOrder(first);
        book.restOrder(second);
        assertEquals(2,book.removeFirstOrderAtBestPrice(Side.SELL));
        assertEquals(Optional.empty(),book.bestSellPrice());
        assertEquals(Optional.of(first),book.peekFirstOrderAtBestPrice(Side.BUY));
    }
    @Test
    public void emptySideThrows(){
        OrderBook book = new OrderBook();
        Exception exception1 = assertThrows(IllegalStateException.class, () -> book.removeFirstOrderAtBestPrice(Side.SELL));
        assertEquals("Nothing to remove", exception1.getMessage());
        Exception exception2 = assertThrows(IllegalStateException.class, () -> book.removeFirstOrderAtBestPrice(Side.BUY));
        assertEquals("Nothing to remove", exception2.getMessage());
    }
    @Test
    public void marketOrderCannotBeRestedAndThrows(){
        Order order = new Order(
                1,
                OrderType.MARKET,
                Side.BUY,
                0,
                10,
                1
        );
        OrderBook book = new OrderBook();
        Exception e = assertThrows(IllegalStateException.class,()->book.restOrder(order));
        assertEquals("OrderType MARKET cannot be rested", e.getMessage());
        assertEquals(Optional.empty(),book.bestBuyPrice());
    }
}
