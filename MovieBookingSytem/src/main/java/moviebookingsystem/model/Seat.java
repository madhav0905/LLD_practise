package moviebookingsystem.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import moviebookingsystem.enums.SeatStatus;
import moviebookingsystem.enums.SeatType;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Seat {
    private String seatId;
    private String seatNumber;
    private SeatType seatType;
    private double price;
    private SeatStatus status;
}
