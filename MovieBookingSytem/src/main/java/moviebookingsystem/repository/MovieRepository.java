package moviebookingsystem.repository;

import moviebookingsystem.model.Movie;
import java.util.List;
import java.util.Optional;

public interface MovieRepository {
    void save(Movie movie);
    Optional<Movie> findById(String movieId);
    List<Movie> findAll();
}
