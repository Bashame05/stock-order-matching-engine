package com.makar.engine.model;

import com.makar.engine.enums.OrderType;
import com.makar.engine.enums.Side;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class FillingTest {
    @Test
    void partialFillReducesRemainingAndStaysOpen(){
        Order order = new Order(
                1, OrderType.LIMIT,
                Side.BUY,
                200,
                10,
                1

        );
        order.fill(5);
        assertEquals(5,order.getRemainingQuantity());
        assertFalse(order.isFilled());
    }
    @Test
    void fullFillClosesTheOrder(){
        Order order = new Order(
                1, OrderType.LIMIT,
                Side.BUY,
                200,
                10,
                1

        );
        order.fill(10);
        assertTrue(order.isFilled());
    }
    @Test
    void twoPartialFillsAddUp(){
        Order order = new Order(
                1, OrderType.LIMIT,
                Side.BUY,
                200,
                10,
                1

        );
        order.fill(5);
        order.fill(2);
        assertEquals(3,order.getRemainingQuantity());
        assertFalse(order.isFilled());
    }
    @Test
    void overFillThrows(){
        Order order = new Order(
                1, OrderType.LIMIT,
                Side.BUY,
                200,
                10,
                1

        );
        assertThrows(IllegalArgumentException.class, () -> order.fill(20));
    }

    @Test
    void negativeFillThrows(){
        Order order = new Order(
                1, OrderType.LIMIT,
                Side.BUY,
                200,
                10,
                1

        );
        assertThrows(IllegalArgumentException.class, () -> order.fill(-1));
    }

    @Test
    void zeroFillThrows(){
        Order order = new Order(
                1, OrderType.LIMIT,
                Side.BUY,
                200,
                10,
                1

        );
        assertThrows(IllegalArgumentException.class, () -> order.fill(0));
    }

    @Test
    void eightThenFiveCase(){
        Order order = new Order(
                1, OrderType.LIMIT,
                Side.BUY,
                200,
                10,
                1

        );
        order.fill(8);
        assertThrows(IllegalArgumentException.class, () -> order.fill(5));
    }

    @Test
    void failedFillLeavesTheOrderUnchanged(){
        Order order = new Order(
                1, OrderType.LIMIT,
                Side.BUY,
                200,
                10,
                1

        );
        order.fill(8);
        assertThrows(IllegalArgumentException.class, () -> order.fill(5));
        assertEquals(2, order.getRemainingQuantity());
    }
    @Test
    void fillExactlyAfterPartialFIll(){
        Order order = new Order(
                1, OrderType.LIMIT,
                Side.BUY,
                200,
                10,
                1

        );
        order.fill(5);
        order.fill(2);
        order.fill(3);
        assertTrue(order.isFilled());
    }
}
