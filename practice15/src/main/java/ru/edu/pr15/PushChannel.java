package ru.edu.pr15;

public final class PushChannel implements NotificationChannel {
    @Override
    public boolean supports(NotificationRequest request) {
        if (request == null || request.type() != ChannelType.PUSH || request.recipient() == null) return false;
        String recipient = request.recipient();
        return recipient.matches("[A-Za-z0-9_-]{16,128}");
    }

    @Override
    public NotificationResult send(NotificationRequest request) {
        if (!supports(request)) throw new IllegalArgumentException("Invalid PUSH recipient");
        return new NotificationResult(true, request.type(), request.recipient(), "Accepted by PUSH simulator");
    }
}

