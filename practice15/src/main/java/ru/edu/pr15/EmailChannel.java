package ru.edu.pr15;

public final class EmailChannel implements NotificationChannel {
    private static final int MAX_ADDRESS_LENGTH = 30;

    @Override
    public boolean supports(NotificationRequest request) {
        if (request == null || request.type() != ChannelType.EMAIL || request.recipient() == null) return false;
        String recipient = request.recipient();
        return recipient.length() <= MAX_ADDRESS_LENGTH && recipient.matches("[^\\s@]+@[^\\s@.]+(?:\\.[^\\s@.]+)+");
    }

    @Override
    public NotificationResult send(NotificationRequest request) {
        if (!supports(request)) throw new IllegalArgumentException("Invalid EMAIL recipient");
        return new NotificationResult(true, request.type(), request.recipient(), "Accepted by EMAIL simulator");
    }
}

