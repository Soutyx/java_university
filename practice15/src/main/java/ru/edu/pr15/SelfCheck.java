package ru.edu.pr15;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public final class SelfCheck {
    private static void equal(Object expected, Object actual) {
        if (!java.util.Objects.equals(expected, actual)) throw new AssertionError(expected + " != " + actual);
    }

    private static void rejects(Class<? extends RuntimeException> expected, Runnable action) {
        try {
            action.run();
            throw new AssertionError("Expected " + expected.getSimpleName());
        } catch (RuntimeException ex) {
            if (!expected.isInstance(ex)) throw ex;
        }
    }

    private static void check(String label, boolean ok) {
        if (!ok) throw new AssertionError(label);
        System.out.println("PASS " + label);
    }
    public static void main(String[] args) throws Exception {
        var service = new NotificationService(ChannelFactory.standard());
        var data = Files.readAllLines(Path.of("data/sample.csv"));
        for (String line : data.subList(1, data.size())) {
            var f = line.split(";", -1);
            var request = new NotificationRequest(ChannelType.valueOf(f[1]), f[2], f[3]);
            if (f[4].equals("ERROR")) {
                rejects(IllegalArgumentException.class, () -> service.notify(request));
            } else {
                equal(Boolean.parseBoolean(f[4]), service.notify(request).sent());
            }
            check(f[0], true);
        }
        var calls = new AtomicInteger();
        NotificationChannel fake = new NotificationChannel() {
            public boolean supports(NotificationRequest request) { return request.recipient().equals("valid"); }
            public NotificationResult send(NotificationRequest request) {
                calls.incrementAndGet();
                return new NotificationResult(true, request.type(), request.recipient(), "Fake");
            }
        };
        var injected = new NotificationService(new ChannelFactory(Map.of(ChannelType.EMAIL, fake)));
        injected.notify(new NotificationRequest(ChannelType.EMAIL, "bad", "Test"));
        injected.notify(new NotificationRequest(ChannelType.EMAIL, "valid", "Test"));
        check("injected channel called only for valid recipient", calls.get() == 1);
        rejects(IllegalArgumentException.class, () -> injected.notify(new NotificationRequest(ChannelType.SMS, "+123456789", "Test")));
        check("unregistered channel", true);
    }
}

