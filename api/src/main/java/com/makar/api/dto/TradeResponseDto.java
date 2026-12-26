package com.makar.api.dto;

import java.math.BigDecimal;

public record TradeResponseDto(
        long buyOrderId,
        long sellOrderId,
        BigDecimal price,
        int quantity
) {}
