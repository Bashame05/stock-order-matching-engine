package com.makar.api;


import com.makar.api.dto.OrderResponseDto;
import com.makar.api.dto.TradeResponseDto;
import com.makar.api.dto.limitorder.LimitOrderRequestDto;
import com.makar.api.mapper.OrderResponseMapper;
import com.makar.api.service.EngineService;
import com.makar.api.util.PaiseConverter;
import com.makar.engine.book.MatchingEngine;
import com.makar.engine.enums.OrderStatus;
import com.makar.engine.enums.Side;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class PlaceLimitOrderTest {
    private EngineService engineService;

    @BeforeEach
    void setUp() {
        PaiseConverter converter = new PaiseConverter(5);
        engineService = new EngineService(
                new MatchingEngine(),
                converter,
                new OrderResponseMapper(converter));   // your mapper's actual name
    }

    @Test
    void placeEmptyOrder(){
        LimitOrderRequestDto request = new LimitOrderRequestDto(Side.BUY,new BigDecimal("100.05"),10);
        OrderResponseDto response = engineService.placeLimitOrder(request);
        assertEquals(1L,response.orderId());
        assertEquals(List.of(),response.tradeList());
        assertEquals(10,response.remainingQuantity());
        assertEquals(OrderStatus.NEW,response.orderStatus());
    }

    @Test
    void placeActualOrder(){
        LimitOrderRequestDto request1 = new LimitOrderRequestDto(Side.SELL,new BigDecimal("100.05"),10);
        LimitOrderRequestDto request2 = new LimitOrderRequestDto(Side.BUY,new BigDecimal("100.10"),5);
        OrderResponseDto response1 = engineService.placeLimitOrder(request1);
        OrderResponseDto response2 = engineService.placeLimitOrder(request2);
        assertEquals(2L,response2.orderId());
        assertEquals(List.of(new TradeResponseDto(2,1,new BigDecimal("100.05"),5)),response2.tradeList());
        assertEquals(0,response2.remainingQuantity());
        assertEquals(OrderStatus.FILLED,response2.orderStatus());
    }
}
