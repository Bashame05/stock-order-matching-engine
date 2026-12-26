package com.makar.api.mapper;

import com.makar.api.dto.TradeResponseDto;
import com.makar.api.dto.OrderResponseDto;
import com.makar.api.util.PaiseConverter;
import com.makar.engine.model.OrderResult;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Function;

@Component
public class OrderResponseMapper implements Function<OrderResult, OrderResponseDto> {
    private final PaiseConverter paiseConverter;
    public OrderResponseMapper(PaiseConverter paiseConverter) {
        this.paiseConverter = paiseConverter;
    }
    @Override
    public OrderResponseDto apply(OrderResult orderResult) {
        List<TradeResponseDto> tradeList = orderResult.tradeList().stream()
                .map(trade -> new TradeResponseDto(trade.buyOrderId(), trade.sellOrderId(), paiseConverter.toRupees(trade.price()), trade.quantity()))
                .toList();
        return new OrderResponseDto(orderResult.orderId(),tradeList, orderResult.remainingQuantity(),orderResult.orderStatus());
    }
}
