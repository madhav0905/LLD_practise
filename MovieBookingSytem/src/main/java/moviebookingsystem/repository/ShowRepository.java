package moviebookingsystem.repository;

import moviebookingsystem.model.Show;
import java.util.List;
import java.util.Optional;

public interface ShowRepository {
    void save(Show show);
    Optional<Show> findById(String showId);
    List<Show> findByMovieId(String movieId);
}
