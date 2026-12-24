package moviebookingsystem.model;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@AllArgsConstructor
@Getter
@Builder
public class Movie {
    private String movieId;
    private String name;
    private int durationInMinutes;
}
