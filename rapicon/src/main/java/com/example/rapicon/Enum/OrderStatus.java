package com.example.rapicon.Enum;

import lombok.Getter;

@Getter
public enum OrderStatus {
    PENDING,
    CONFIRMED,
    PROCESSING,
    PACKED,
    SHIPPED,
    OUT_FOR_DELIVERY,
    DELIVERED,

    CANCELLED,
    REJECTED,

    RETURN_REQUESTED,
    RETURN_APPROVED,
    RETURNED,

    REFUNDED,
    FAILED
}
