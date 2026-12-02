package ru.edu.pr15;

import java.util.Map;

public final class ChannelFactory {
    private final Map<ChannelType, NotificationChannel> channels;

    public ChannelFactory(Map<ChannelType, NotificationChannel> channels) {
        this.channels = Map.copyOf(channels);
    }

    public static ChannelFactory standard() {
        return new ChannelFactory(Map.of(
                ChannelType.EMAIL, new EmailChannel(),
                ChannelType.SMS, new SmsChannel(),
                ChannelType.INTERNAL, new InternalChannel(),
                ChannelType.PUSH, new PushChannel()));
    }

    public NotificationChannel get(ChannelType type) {
        if (type == null || !channels.containsKey(type)) {
            throw new IllegalArgumentException("Unregistered channel: " + type);
        }
        return channels.get(type);
    }
}

