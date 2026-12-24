package moviebookingsystem.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@AllArgsConstructor
@Getter
@Builder
public class Show {

    private String showId;
    private String movieId;
    private LocalDateTime startTime;
    private List<Seat> seats;
}
