package ru.edu.pr07;

public class PickupPolicy implements DeliveryPolicy {
    @Override
    public boolean supports(DeliveryRequest request) { return true; }

    @Override
    public double calculateCost(DeliveryRequest request) { return 0; }
}

