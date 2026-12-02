package ru.edu.pr15;

public final class InternalChannel implements NotificationChannel {
    @Override
    public boolean supports(NotificationRequest request) {
        if (request == null || request.type() != ChannelType.INTERNAL || request.recipient() == null) return false;
        String recipient = request.recipient();
        return recipient.matches("[A-Za-z0-9_]{3,30}");
    }

    @Override
    public NotificationResult send(NotificationRequest request) {
        if (!supports(request)) throw new IllegalArgumentException("Invalid INTERNAL recipient");
        return new NotificationResult(true, request.type(), request.recipient(), "Accepted by INTERNAL simulator");
    }
}

