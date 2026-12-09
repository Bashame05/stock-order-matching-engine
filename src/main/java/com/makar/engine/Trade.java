package com.makar.engine;

public record Trade(
        long buyOrderId,
        long sellOrderId,
        long price,
        int quantity
) {
}
