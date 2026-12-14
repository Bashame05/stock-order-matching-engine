package com.makar.engine;

import com.makar.engine.enums.Side;
import com.makar.engine.model.Order;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class OrderTest {
    @Test
    void remainingQuantityAtCreation(){
        Order order = new Order(
                1,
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
                1,
                Side.BUY,
                200,
                10,
                1
        );
        assertFalse(order.isFilled());
    }

    @Test
    void newOrderWithPriceZero(){
        assertThrows(IllegalArgumentException.class,()->new Order(
                1,
                Side.BUY,
                0,
                10,
                1
        ));
    }
    @Test
    void newOrderWithPriceNegative(){
        assertThrows(IllegalArgumentException.class,()->new Order(
                1,
                Side.BUY,
                -123,
                10,
                1
        ));
    }
    @Test
    void newOrderWithQuantityZero(){
        assertThrows(IllegalArgumentException.class,()->new Order(
                1,
                Side.BUY,
                120,
                0,
                1
        ));
    }
    @Test
    void newOrderWithQuantityNegative(){
        assertThrows(IllegalArgumentException.class,()->new Order(
                1,
                Side.BUY,
                -12,
                10,
                1
        ));
    }
    @Test
    void newOrderWithNullSide(){
        assertThrows(NullPointerException.class,()->new Order(
                        1,
                        null,
                        0,
                        10,
                        1
                ));
    }
}
