package ru.edu.pr15;

public record NotificationRequest(ChannelType type, String recipient, String message) {}

