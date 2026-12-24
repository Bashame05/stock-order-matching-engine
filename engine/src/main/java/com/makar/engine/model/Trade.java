package com.makar.engine.model;

public record Trade(
        long buyOrderId,
        long sellOrderId,
        long price,
        int quantity
) {
}
