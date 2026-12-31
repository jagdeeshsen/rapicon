package com.example.rapicon.Enum;

import lombok.Getter;

@Getter
public enum PaymentStatus {
    PENDING,
    PROCESSING,
    PAID,
    PARTIALLY_PAID,

    FAILED,
    CANCELLED,
    EXPIRED,

    REFUND_PENDING,
    PARTIALLY_REFUNDED,
    REFUNDED
}
