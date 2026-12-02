package ru.edu.pr07;

public class LockerPolicy implements DeliveryPolicy {
    private static final double MIN_COST = 30;
    private static final double COST_PER_KM = 10;

    @Override
    public boolean supports(DeliveryRequest request) {
        return request.type() == DeliveryType.LOCKER;
    }

    @Override
    public double calculateCost(DeliveryRequest request) {
        return Math.max(MIN_COST, request.distanceKm() * COST_PER_KM);
    }
}
