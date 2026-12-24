package com.makar.engine.model;

import com.makar.engine.enums.OrderType;
import com.makar.engine.enums.Side;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class OrderTest {
    @Test
    void remainingQuantityAtCreation(){
        Order order = new Order(
                1, OrderType.LIMIT,
                Side.BUY,
                200,
                10,
                1

        );
        assertEquals(order.getOriginalQuantity(), order.getRemainingQuantity());
    }

    @Test
    void isNewOrderFilled(){
        Order order = new Order(
                1, OrderType.LIMIT,
                Side.BUY,
                200,
                10,
                1
        );
        assertFalse(order.isFilled());
    }

    @Test
    void newLimitOrderWithPriceZero(){
        assertThrows(IllegalArgumentException.class,()->new Order(
                1, OrderType.LIMIT,
                Side.BUY,
                0,
                10,
                1
        ));
    }
    @Test
    void newLimitOrderWithPriceNegative(){
        assertThrows(IllegalArgumentException.class,()->new Order(
                1, OrderType.LIMIT,
                Side.BUY,
                -123,
                10,
                1
        ));
    }
    @Test
    void newOrderWithQuantityZero(){
        assertThrows(IllegalArgumentException.class,()->new Order(
                1, OrderType.LIMIT,
                Side.BUY,
                120,
                0,
                1
        ));
    }
    @Test
    void newOrderWithQuantityNegative(){
        assertThrows(IllegalArgumentException.class,()->new Order(
                1, OrderType.LIMIT,
                Side.BUY,
                -12,
                10,
                1
        ));
    }
    @Test
    void newOrderWithNullSide(){
        assertThrows(NullPointerException.class,()->new Order(
                        1, OrderType.LIMIT,
                        null,
                        0,
                        10,
                        1
                ));
    }
    @Test
    void newMarketOrderWithPriceGreaterThanZero(){
        assertThrows(IllegalArgumentException.class,()->new Order(
                1,
                OrderType.MARKET,
                Side.BUY,
                120,
                10,
                1
        ));
    }
    @Test
    void newMarketOrderWithCorrectPrice(){
        Order order = new Order(
                1, OrderType.MARKET,
                Side.BUY,
                0,
                10,
                1

        );
        assertEquals(0L,order.getOrderPrice());
        assertEquals(OrderType.MARKET,order.getOrderType());
    }
    @Test
    void nullOrderTypeIsRejected(){
        assertThrows(NullPointerException.class,()->new Order(
                1,
                null,
                Side.BUY,
                200,
                10,
                1

        ));
    }
}
