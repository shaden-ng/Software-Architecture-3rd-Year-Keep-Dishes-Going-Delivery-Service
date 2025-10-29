package com.example.delivery.domain.courier;

import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.UUID;

@ValueObject
public record CourierId(UUID id) {
    public CourierId {
        Assert.notNull(id, "CourierId value must not be null");
    }
}

