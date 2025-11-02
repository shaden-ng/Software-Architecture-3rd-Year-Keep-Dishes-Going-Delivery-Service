package com.example.delivery.api.dtos;

import com.example.delivery.domain.order.OrderId;

import java.util.UUID;

public record CourierDto(
        UUID courierId,
        String name,
        OrderId activeOrderId
) {}

