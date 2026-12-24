package moviebookingsystem.repository.impl;

import moviebookingsystem.model.Movie;
import moviebookingsystem.repository.MovieRepository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryMovieRepository implements MovieRepository {

    private final Map<String, Movie> movies = new ConcurrentHashMap<>();

    @Override
    public void save(Movie movie) {
        movies.put(movie.getMovieId(), movie);
    }

    @Override
    public Optional<Movie> findById(String movieId) {
        return Optional.ofNullable(movies.get(movieId));
    }

    @Override
    public List<Movie> findAll() {
        return List.copyOf(movies.values());
    }
}
