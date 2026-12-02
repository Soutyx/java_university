package ru.edu.pr07;

public class DeliveryService {
    private final DeliveryPolicyFactory factory;

    public DeliveryService() { this(new DeliveryPolicyFactory()); }

    public DeliveryService(DeliveryPolicyFactory factory) {
        if (factory == null) throw new IllegalArgumentException("factory is null");
        this.factory = factory;
    }

    public double calculate(DeliveryRequest request) {
        if (request == null) throw new IllegalArgumentException("request is null");
        DeliveryPolicy policy = factory.get(request.type());
        if (!policy.supports(request)) {
            throw new IllegalArgumentException("unsupported request: " + request.type());
        }
        return policy.calculateCost(request);
    }
}
