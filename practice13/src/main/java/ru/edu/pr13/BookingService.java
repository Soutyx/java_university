package ru.edu.pr13;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public final class BookingService {
    private static final Duration MIN_DURATION = Duration.ofMinutes(30);
    private static final Duration MAX_DURATION = Duration.ofHours(8);
    private static final Duration DEFAULT_BUFFER = Duration.ofMinutes(5);

    private final BookingRepository repository;
    private final Duration buffer;

    public BookingService(BookingRepository repository) { this(repository, DEFAULT_BUFFER); }

    public BookingService(BookingRepository repository, Duration buffer) {
        this.repository = Objects.requireNonNull(repository, "repository");
        this.buffer = Objects.requireNonNull(buffer, "buffer");
        if (buffer.isNegative()) throw new IllegalArgumentException("buffer must be nonnegative");
    }

    public Booking book(String room, LocalDateTime start, LocalDateTime end, LocalDateTime clockNow) {
        validate(room, start, end, clockNow);
        synchronized (repository) {
            var conflict = findConflict(room, start, end);
            if (conflict.isPresent()) {
                throw new IllegalStateException("Conflict with booking " + conflict.get().id());
            }
            var booking = new Booking(UUID.randomUUID().toString(), room, start, end);
            repository.save(booking);
            return booking;
        }
    }

    public boolean isAvailable(String room, LocalDateTime start, LocalDateTime end, LocalDateTime clockNow) {
        validate(room, start, end, clockNow);
        return findConflict(room, start, end).isEmpty();
    }

    public static boolean overlaps(LocalDateTime aStart, LocalDateTime aEnd,
                                   LocalDateTime bStart, LocalDateTime bEnd) {
        return aStart.isBefore(bEnd) && bStart.isBefore(aEnd);
    }

    private Optional<Booking> findConflict(String room, LocalDateTime start, LocalDateTime end) {
        return repository.findByRoom(room).stream()
                .filter(b -> overlaps(start, end, b.start(), b.end()) || gapTooShort(start, end, b))
                .findFirst();
    }

    private boolean gapTooShort(LocalDateTime start, LocalDateTime end, Booking b) {
        Duration gap = !end.isAfter(b.start()) ? Duration.between(end, b.start())
                : Duration.between(b.end(), start);
        return gap.compareTo(buffer) < 0;
    }

    private static void validate(String room, LocalDateTime start, LocalDateTime end, LocalDateTime now) {
        if (room == null || room.isBlank() || start == null || end == null || now == null) {
            throw new IllegalArgumentException("Room and timestamps are required");
        }
        if (!end.isAfter(start)) throw new IllegalArgumentException("End must follow start");
        if (start.isBefore(now)) throw new IllegalArgumentException("Start is in the past");
        Duration duration = Duration.between(start, end);
        if (duration.compareTo(MIN_DURATION) < 0 || duration.compareTo(MAX_DURATION) > 0) {
            throw new IllegalArgumentException("Duration must be between " + MIN_DURATION + " and " + MAX_DURATION);
        }
    }
}

