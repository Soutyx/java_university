package ru.edu.pr15;

import java.util.Objects;

public final class NotificationService {
    private final ChannelFactory factory;

    public NotificationService(ChannelFactory factory) {
        this.factory = Objects.requireNonNull(factory, "factory");
    }

    public NotificationResult notify(NotificationRequest request) {
        if (request == null || request.type() == null || request.recipient() == null
                || request.recipient().isBlank() || request.message() == null || request.message().isBlank()) {
            throw new IllegalArgumentException("Type, recipient and message are required");
        }
        var channel = factory.get(request.type());
        if (!channel.supports(request)) {
            return new NotificationResult(false, request.type(), request.recipient(), "Invalid recipient");
        }
        return channel.send(request);
    }
}

