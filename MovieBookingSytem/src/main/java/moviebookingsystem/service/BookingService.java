package moviebookingsystem.service;

import lombok.AllArgsConstructor;
import moviebookingsystem.enums.BookingStatus;
import moviebookingsystem.enums.SeatStatus;
import moviebookingsystem.model.*;
import moviebookingsystem.repository.BookingRepository;
import moviebookingsystem.repository.MovieRepository;
import moviebookingsystem.repository.ShowRepository;
import moviebookingsystem.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

@AllArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final MovieRepository movieRepository;
    private final ShowRepository showRepository;

    public BookingService(BookingRepository bookingRepository, UserRepository userRepository, MovieRepository movieRepository, ShowRepository showRepository) {
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
        this.movieRepository = movieRepository;
        this.showRepository = showRepository;
    }

    Map<String, ReentrantLock> seatLocks = new ConcurrentHashMap<>();
    Map<String, ReentrantLock> bookingLocks = new ConcurrentHashMap<>();

    public Booking bookSeats(
            String userId,
            String showId,
            List<String> seatIds) {
        // Validate user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Show show = showRepository.findById(showId)
                .orElseThrow(() -> new IllegalArgumentException("Show not found"));
        if (LocalDateTime.now().isAfter(show.getStartTime())) {
            throw new IllegalArgumentException("Show already started");
        }
        if (seatIds == null || seatIds.isEmpty()) {
            throw new IllegalArgumentException("InValid seats");
        }
        List<String> sortedSeatIds = new ArrayList<>(seatIds);
        Collections.sort(sortedSeatIds);

        List<ReentrantLock> locks = sortedSeatIds.stream().
                map((id) -> seatLocks.computeIfAbsent(showId + ":" + id,
                        key -> new ReentrantLock() )).toList();
        int acquired = 0;
        try {
            for (ReentrantLock lock : locks) {
                lock.lock();
                acquired++;
            }
            List<Seat> seats = show.getSeats().stream()
                    .filter(s -> sortedSeatIds.contains(s.getSeatId()))
                    .toList();

            if (seats.size() != seatIds.size()) {
                throw new RuntimeException("Invalid seat ID");
            }

            boolean available = seats.stream()
                    .allMatch(seat -> seat.getStatus() == SeatStatus.AVAILABLE);

            if (!available) {
                throw new RuntimeException("Seats not available");
            }

            double totalPrice = seats.stream()
                    .mapToDouble(s -> s.getPrice())
                    .sum();

            Booking booking = Booking.builder()
                    .bookingId(UUID.randomUUID().toString())
                    .userId(userId)
                    .showId(showId)
                    .seatIds(new ArrayList<>(seatIds))
                    .totalPrice(totalPrice)
                    .status(BookingStatus.BOOKED)
                    .bookingTime(LocalDateTime.now())
                    .build();

            bookingRepository.save(booking);
            seats.forEach(seat -> seat.setStatus(SeatStatus.BOOKED));
            showRepository.save(show);
            return booking;
        } finally {
            for (int i = acquired - 1; i >= 0; i--) {
                locks.get(i).unlock();
            }
        }

    }
    public void cancelBooking(String bookingId) {

        // 1. Find booking
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Booking not found"));

        // 2. Acquire booking-level lock
        ReentrantLock bookingLock = bookingLocks.computeIfAbsent(
                bookingId,
                id -> new ReentrantLock()
        );

        bookingLock.lock();

        try {

            // 3. Validate booking status
            if (booking.getStatus() == BookingStatus.CANCELLED) {
                throw new IllegalArgumentException("Booking already cancelled");
            }

            // 4. Find show
            Show show = showRepository.findById(booking.getShowId())
                    .orElseThrow(() ->
                            new IllegalArgumentException("Show not found"));

            // 5. Validate show time
            if (!LocalDateTime.now().isBefore(show.getStartTime())) {
                throw new IllegalArgumentException(
                        "Cannot cancel after show has started");
            }

            // 6. Acquire seat locks in sorted order
            List<String> sortedSeatIds = new ArrayList<>(booking.getSeatIds());
            Collections.sort(sortedSeatIds);

            List<ReentrantLock> locks = sortedSeatIds.stream()
                    .map(seatId -> seatLocks.computeIfAbsent(
                            show.getShowId() + ":" + seatId,
                            id -> new ReentrantLock()
                    ))
                    .toList();

            int acquired = 0;

            try {

                for (ReentrantLock lock : locks) {
                    lock.lock();
                    acquired++;
                }

                // 7. Find booking seats
                Map<String, Seat> seatsById = new HashMap<>();

                for (Seat seat : show.getSeats()) {
                    seatsById.put(seat.getSeatId(), seat);
                }

                List<Seat> seats = new ArrayList<>();

                for (String seatId : sortedSeatIds) {
                    Seat seat = seatsById.get(seatId);

                    if (seat == null || seat.getStatus() != SeatStatus.BOOKED) {
                        throw new IllegalStateException(
                                "Booking seat state is inconsistent: " + seatId);
                    }

                    seats.add(seat);
                }

                // 8. Release seats
                seats.forEach(seat -> seat.setStatus(SeatStatus.AVAILABLE));

                // 9. Update show
                showRepository.save(show);

                // 10. Update booking
                booking.setStatus(BookingStatus.CANCELLED);
                bookingRepository.save(booking);

            } finally {

                // Release seat locks in reverse order
                for (int i = acquired - 1; i >= 0; i--) {
                    locks.get(i).unlock();
                }
            }

        } finally {
            bookingLock.unlock();
        }
    }

    // 3. Get all bookings made by a user
    public List<Booking> getBookingsByUser(String userId) {
        return bookingRepository.findByUserId(userId);
    }

    // 4. Get booking by ID
    public Optional<Booking> getBookingById(String bookingId) {
        return bookingRepository.findById(bookingId);
    }

    // 5. Get available seats for a show
    public List<Seat> getAvailableSeats(String showId) {
        Show show = showRepository.findById(showId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Show not found"));

        return show.getSeats().stream().
                filter(s -> s.getStatus() == SeatStatus.AVAILABLE).
                toList();

    }

    // 6. Get show details
    public Optional<Show> getShowDetails(String showId) {
        // TODO
        return showRepository.findById(showId);
    }

    // 7. Get all shows for a movie
    public List<Show> getShowsByMovie(String movieId) {
        // TODO
        return showRepository.findByMovieId(movieId);
    }

    // 8. Get movie details
    public Optional<Movie> getMovieDetails(String movieId) {
        // TODO
        return movieRepository.findById(movieId);
    }


}
