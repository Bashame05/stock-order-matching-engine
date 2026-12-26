package com.makar.api.dto;

import com.makar.engine.enums.OrderStatus;
import java.util.List;

public record OrderResponseDto(
        long orderId,
        List<TradeResponseDto> tradeList,
        int remainingQuantity,
        OrderStatus orderStatus
) {
}
