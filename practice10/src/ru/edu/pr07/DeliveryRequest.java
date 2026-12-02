package ru.edu.pr07;

public record DeliveryRequest(DeliveryType type, double distanceKm, double weightKg, double orderAmount) {
    public DeliveryRequest {
        if (type == null) throw new IllegalArgumentException("type is null");
        if (!Double.isFinite(distanceKm) || distanceKm < 0) throw new IllegalArgumentException("invalid distance");
        if (!Double.isFinite(weightKg) || weightKg < 0) throw new IllegalArgumentException("invalid weight");
        if (!Double.isFinite(orderAmount) || orderAmount < 0) throw new IllegalArgumentException("invalid order amount");
    }
}

