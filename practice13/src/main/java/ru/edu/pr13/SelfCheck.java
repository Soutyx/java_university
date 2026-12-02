package ru.edu.pr13;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDateTime;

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
        var now = LocalDateTime.parse("2026-12-02T17:00");
        var start = now.plusHours(1);
        var repository = new BookingRepository();
        var service = new BookingService(repository);
        var existing = service.book("A", start, start.plusHours(1), now);
        equal(Duration.ofHours(1), existing.duration());
        check("booking saved", repository.findByRoom("A").size() == 1);
        check("overlap", !service.isAvailable("A", start.plusMinutes(15), start.plusHours(2), now));
        check("other room", service.isAvailable("B", start, start.plusHours(1), now));
        check("availability does not save", repository.findByRoom("B").isEmpty());
        check("four minutes buffer", !service.isAvailable("A", start.plusMinutes(64), start.plusHours(2), now));
        check("five minutes buffer", service.isAvailable("A", start.plusMinutes(65), start.plusHours(2), now));
        check("before booking buffer", service.isAvailable("A", start.minusMinutes(35), start.minusMinutes(5), now));
        check("touching is not overlap", !BookingService.overlaps(start, start.plusHours(1), start.plusHours(1), start.plusHours(2)));
        rejects(IllegalStateException.class, () -> service.book("A", start, start.plusHours(1), now));
        check("conflict does not save", repository.findByRoom("A").size() == 1);
        var zero = new BookingService(repository, Duration.ZERO);
        check("touching allowed at zero buffer", zero.isAvailable("A", start.plusHours(1), start.plusHours(2), now));

        var data = Files.readAllLines(Path.of("data/sample.csv"));
        for (String line : data.subList(1, data.size())) {
            var fields = line.split(";", -1);
            Runnable probe = () -> service.isAvailable("B", LocalDateTime.parse(fields[1]),
                    LocalDateTime.parse(fields[2]), now);
            if (fields[3].equals("INVALID")) rejects(IllegalArgumentException.class, probe);
            else probe.run();
            check(fields[0], true);
        }
    }
}

