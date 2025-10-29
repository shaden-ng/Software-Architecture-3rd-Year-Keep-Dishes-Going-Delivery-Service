package com.example.delivery.api.dtos;

import com.example.delivery.domain.courier.Courier;

import java.util.UUID;

public record CourierDto(UUID id, String name, UUID activeOrderId) {

    public static CourierDto fromDomain(Courier courier) {
        UUID activeOrderId = courier.getActiveOrder() != null
                ? courier.getActiveOrder().getId().id()
                : null;
        return new CourierDto(courier.getId().id(), courier.getName(), activeOrderId);
    }
}

