package com.makar.engine.model;

import com.makar.engine.enums.OrderStatus;

import java.util.List;

public record OrderResult(
        List<Trade> tradeList,
        int remainingQuantity,
        OrderStatus orderStatus
) {
}
