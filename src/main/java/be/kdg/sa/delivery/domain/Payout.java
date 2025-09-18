package be.kdg.sa.delivery.domain;

import be.kdg.sa.delivery.util.Duration;

public class Payout {
    public static final double BASE_COMPENSATION = 3.0d;
    public static final double RATE_PER_MINUTE = 0.3d;

    private String id; // keycloak id
    private double amount;
    private Duration duration;
}
