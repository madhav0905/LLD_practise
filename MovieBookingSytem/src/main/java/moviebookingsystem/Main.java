package moviebookingsystem;

import moviebookingsystem.enums.*;
import moviebookingsystem.model.*;
import moviebookingsystem.repository.impl.*;
import moviebookingsystem.service.BookingService;

import java.time.LocalDateTime;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        // 1. Initialize repositories
        InMemoryUserRepository userRepository =
                new InMemoryUserRepository();

        InMemoryMovieRepository movieRepository =
                new InMemoryMovieRepository();

        InMemoryShowRepository showRepository =
                new InMemoryShowRepository();

        InMemoryBookingRepository bookingRepository =
                new InMemoryBookingRepository();

        // 2. Initialize service
        BookingService bookingService = new BookingService(
                bookingRepository,
                userRepository,
                movieRepository,
                showRepository
        );
        // 3. Create users
        User user1 = User.builder()
                .userId("U1")
                .name("Madhav")
                .build();

        User user2 = User.builder()
                .userId("U2")
                .name("Rahul")
                .build();

        userRepository.save(user1);
        userRepository.save(user2);

        // 4. Create movie
        Movie movie = Movie.builder()
                .movieId("M1")
                .name("Avengers")
                .durationInMinutes(180)
                .build();

        movieRepository.save(movie);

        // 5. Create seats
        List<Seat> seats = List.of(
                Seat.builder()
                        .seatId("S1")
                        .seatNumber("A1")
                        .seatType(SeatType.NORMAL)
                        .price(150)
                        .status(SeatStatus.AVAILABLE)
                        .build(),

                Seat.builder()
                        .seatId("S2")
                        .seatNumber("A2")
                        .seatType(SeatType.NORMAL)
                        .price(150)
                        .status(SeatStatus.AVAILABLE)
                        .build(),

                Seat.builder()
                        .seatId("S3")
                        .seatNumber("A3")
                        .seatType(SeatType.PREMIUM)
                        .price(250)
                        .status(SeatStatus.AVAILABLE)
                        .build(),

                Seat.builder()
                        .seatId("S4")
                        .seatNumber("A4")
                        .seatType(SeatType.PREMIUM)
                        .price(250)
                        .status(SeatStatus.AVAILABLE)
                        .build()
        );

        // 6. Create show
        Show show = Show.builder()
                .showId("SH1")
                .movieId("M1")
                .startTime(LocalDateTime.now().plusDays(1))
                .seats(seats)
                .build();

        showRepository.save(show);

        // 7. Display available seats
        System.out.println("\nAvailable seats initially:");
        bookingService.getAvailableSeats("SH1")
                .forEach(seat ->
                        System.out.println(seat.getSeatNumber()));

        // 8. Book seats
        System.out.println("\nBooking seats A1 and A2...");

        Booking booking = bookingService.bookSeats(
                "U1",
                "SH1",
                List.of("S1", "S2")
        );

        System.out.println("Booking successful!");
        System.out.println("Booking ID: " + booking.getBookingId());
        System.out.println("Total price: " + booking.getTotalPrice());

        // 9. Display available seats after booking
        System.out.println("\nAvailable seats after booking:");
        bookingService.getAvailableSeats("SH1")
                .forEach(seat ->
                        System.out.println(seat.getSeatNumber()));

        // 10. Try booking already booked seat
        System.out.println("\nTrying to book A1 again...");

        try {
            bookingService.bookSeats(
                    "U2",
                    "SH1",
                    List.of("S1")
            );
        } catch (Exception e) {
            System.out.println("Expected failure: " + e.getMessage());
        }

        // 11. Cancel booking
        System.out.println("\nCancelling booking...");

        bookingService.cancelBooking(booking.getBookingId());

        System.out.println("Booking cancelled!");

        // 12. Display available seats after cancellation
        System.out.println("\nAvailable seats after cancellation:");
        bookingService.getAvailableSeats("SH1")
                .forEach(seat ->
                        System.out.println(seat.getSeatNumber()));

        System.out.println("\nMovie Booking System demo completed!");
    }
}
