package com.makar.api;

import com.makar.api.util.PaiseConverter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

// These tests use the bean from application.yaml.
// They assume exchange.tick-size-paise is 5. If that changes, the tick test may fail.
@SpringBootTest
public class PaiseConverterTest {

    @Autowired
    private PaiseConverter converter;

    @Test
    public void convertsWholeRupeesToPaise() {
        assertEquals(10000L, converter.toPaise(new BigDecimal("100.00")));
    }

    @Test
    public void convertsRupeesWithPaiseToPaise() {
        assertEquals(10005L, converter.toPaise(new BigDecimal("100.05")));
    }

    @Test
    public void convertsOneDecimalPrice() {
        assertEquals(10050L, converter.toPaise(new BigDecimal("100.5")));
    }

    @Test
    public void rejectsMoreThanTwoDecimals() {
        Exception e = assertThrows(IllegalArgumentException.class,
                () -> converter.toPaise(new BigDecimal("100.555")));
        assertEquals("Price can only have two decimals", e.getMessage());
    }

    @Test
    public void rejectsZeroPrice() {
        Exception e = assertThrows(IllegalArgumentException.class,
                () -> converter.toPaise(new BigDecimal("0")));
        assertEquals("Price can not be less or equal than zero", e.getMessage());
    }

    @Test
    public void rejectsNegativePrice() {
        Exception e = assertThrows(IllegalArgumentException.class,
                () -> converter.toPaise(new BigDecimal("-5")));
        assertEquals("Price can not be less or equal than zero", e.getMessage());
    }

    @Test
    public void rejectsPriceThatIsNotAMultipleOfTheTick() {
        Exception e = assertThrows(IllegalArgumentException.class,
                () -> converter.toPaise(new BigDecimal("100.03")));
        assertEquals("Price should be a multiple of tick size Rs.0.05", e.getMessage());
    }

    @Test
    public void constructorRejectsZeroTick() {
        Exception e = assertThrows(IllegalArgumentException.class,
                () -> new PaiseConverter(0));
        assertEquals("tickSizePaise must be greater than 0.", e.getMessage());
    }

    @Test
    public void constructorRejectsNegativeTick() {
        assertThrows(IllegalArgumentException.class,
                () -> new PaiseConverter(-5));
    }

    @Test
    public void testToRupees(){
        assertEquals(new BigDecimal("100.05"),converter.toRupees(10005L));
        assertEquals(new BigDecimal("100.00"),converter.toRupees(10000L));
    }
}