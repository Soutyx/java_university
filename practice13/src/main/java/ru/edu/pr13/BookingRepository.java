package ru.edu.pr13;

import java.util.ArrayList;
import java.util.List;

public final class BookingRepository {
    private final List<Booking> bookings = new ArrayList<>();

    public synchronized void save(Booking booking) { bookings.add(booking); }

    public synchronized List<Booking> findByRoom(String roomId) {
        return bookings.stream().filter(b -> b.roomId().equals(roomId)).toList();
    }
}

