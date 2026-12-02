package ru.edu.pr15;

public final class SmsChannel implements NotificationChannel {
    @Override
    public boolean supports(NotificationRequest request) {
        if (request == null || request.type() != ChannelType.SMS || request.recipient() == null) return false;
        String recipient = request.recipient();
        return recipient.matches("\\+[1-9][0-9]{7,14}");
    }

    @Override
    public NotificationResult send(NotificationRequest request) {
        if (!supports(request)) throw new IllegalArgumentException("Invalid SMS recipient");
        return new NotificationResult(true, request.type(), request.recipient(), "Accepted by SMS simulator");
    }
}

