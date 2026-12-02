package ru.edu.pr15;

public record NotificationResult(boolean sent, ChannelType type, String recipient, String detail) {}

