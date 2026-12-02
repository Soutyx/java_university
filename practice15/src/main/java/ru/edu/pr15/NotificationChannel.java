package ru.edu.pr15;

public interface NotificationChannel {
    boolean supports(NotificationRequest request);
    NotificationResult send(NotificationRequest request);
}

