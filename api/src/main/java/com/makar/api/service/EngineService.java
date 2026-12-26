package com.makar.api.service;

import com.makar.api.dto.limitorder.LimitOrderRequestDto;
import com.makar.api.dto.OrderResponseDto;
import com.makar.api.mapper.OrderResponseMapper;
import com.makar.api.util.PaiseConverter;
import com.makar.engine.book.MatchingEngine;
import com.makar.engine.enums.Side;
import com.makar.engine.model.OrderResult;
import org.springframework.stereotype.Service;

@Service
public class EngineService {
    private final MatchingEngine matchingEngine;
    private final PaiseConverter paiseConverter;
    private final OrderResponseMapper orderResponseMapper;
    public EngineService(MatchingEngine matchingEngine, PaiseConverter paiseConverter, OrderResponseMapper limitOrderResponseMapper) {
        this.matchingEngine =  matchingEngine;
        this.paiseConverter = paiseConverter;
        this.orderResponseMapper = limitOrderResponseMapper;
    }

    public OrderResponseDto placeLimitOrder(LimitOrderRequestDto limitOrderRequestDto) {
        long price = paiseConverter.toPaise(limitOrderRequestDto.price());
        int quantity = limitOrderRequestDto.quantity();
        Side side = limitOrderRequestDto.side();
        OrderResult result = matchingEngine.placeLimitOrder(side,price,quantity);
        return orderResponseMapper.apply(result);
    }
}
