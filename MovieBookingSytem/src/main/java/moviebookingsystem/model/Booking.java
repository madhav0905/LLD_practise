package moviebookingsystem.model;

import lombok.*;
import moviebookingsystem.enums.BookingStatus;

import java.time.LocalDateTime;
import java.util.List;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Booking {
    private String bookingId;
    private String userId;
    private String showId;
    private List<String> seatIds;
    private double totalPrice;
    private BookingStatus status;
    private LocalDateTime bookingTime;
}