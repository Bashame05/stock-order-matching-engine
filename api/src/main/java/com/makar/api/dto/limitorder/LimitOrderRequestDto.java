package com.makar.api.dto.limitorder;

import com.makar.engine.enums.Side;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record LimitOrderRequestDto(
        @NotNull(message = "Side cannot be null")
        Side side,
        @NotNull(message = "Price cannot be null")
        @Positive(message = "Price must be greater than zero")
        BigDecimal price,
        @NotNull(message = "Quantity cannot be null")
        @Min(value = 1 , message = "Quantity cannot be zero or less")
        Integer quantity
) {
}
