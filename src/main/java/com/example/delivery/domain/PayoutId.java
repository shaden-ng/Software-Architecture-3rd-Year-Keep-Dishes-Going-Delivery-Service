package com.example.delivery.domain;

import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.UUID;

@ValueObject
public record PayoutId(UUID id) {
    public PayoutId {
        Assert.notNull(id, "PayoutId value must not be null");
    }

    public static PayoutId newId() {
        return new PayoutId(UUID.randomUUID());
    }
}

