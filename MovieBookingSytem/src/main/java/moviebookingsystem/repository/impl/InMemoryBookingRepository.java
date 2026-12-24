package moviebookingsystem.repository.impl;

import moviebookingsystem.model.Booking;
import moviebookingsystem.repository.BookingRepository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryBookingRepository implements BookingRepository {

    private final Map<String, Booking> bookings = new ConcurrentHashMap<>();

    private final Map<String, Set<String>> userBookings = new ConcurrentHashMap<>();

    @Override
    public synchronized void save(Booking booking) {
        Booking existing = bookings.put(booking.getBookingId(), booking);

        if (existing != null &&
                !existing.getUserId().equals(booking.getUserId())) {
            Set<String> oldBookings = userBookings.get(existing.getUserId());
            if (oldBookings != null) {
                oldBookings.remove(booking.getBookingId());
            }
        }

        userBookings.computeIfAbsent(
                booking.getUserId(),
                id -> ConcurrentHashMap.newKeySet()
        ).add(booking.getBookingId());
    }

    @Override
    public Optional<Booking> findById(String bookingId) {
        return Optional.ofNullable(bookings.get(bookingId));
    }

    @Override
    public List<Booking> findByUserId(String userId) {
        Set<String> bookingIds = userBookings.get(userId);

        if (bookingIds == null) {
            return Collections.emptyList();
        }

        return bookingIds.stream()
                .map(bookings::get)
                .filter(Objects::nonNull)
                .toList();
    }
}
