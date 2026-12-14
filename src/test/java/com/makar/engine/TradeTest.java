package com.makar.engine;

import com.makar.engine.model.Trade;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class TradeTest {
    @Test
    public void tradeHoldsCorrectValues(){
        Trade trade = new Trade(
                1,
                2,
                200,
                10
        );
        assertEquals(1,trade.buyOrderId());
        assertEquals(2,trade.sellOrderId());
        assertEquals(200,trade.price());
        assertEquals(10,trade.quantity());
    }
    @Test
    public void twoSameTradesAreEqual(){
        Trade trade1 = new Trade(
                1,
                1,
                200,
                10
        );
        Trade trade2 = new Trade(
                1,
                1,
                200,
                10
        );
        assertTrue(trade1.equals(trade2));
        assertTrue(trade1.hashCode() == trade2.hashCode());
    }
    @Test
    public void twoDifferentTradesAreNotEqual(){
        Trade trade1 = new Trade(
                1,
                1,
                200,
                10
        );
        Trade trade2 = new Trade(
                1,
                2,
                200,
                10
        );
        assertFalse(trade1.equals(trade2));
    }
}
