package com.makar.engine.model;

import com.makar.engine.enums.CancellationStatus;

public record CancellationResult(
        Long orderId,
        CancellationStatus cancellationStatus,
        int originalQuantity,
        int cancelledQuantity
) {
}
