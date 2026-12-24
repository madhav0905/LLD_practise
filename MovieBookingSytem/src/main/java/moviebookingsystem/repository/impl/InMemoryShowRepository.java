package moviebookingsystem.repository.impl;

import moviebookingsystem.model.Show;
import moviebookingsystem.repository.ShowRepository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryShowRepository implements ShowRepository {

    private final Map<String, Show> shows = new ConcurrentHashMap<>();

    @Override
    public void save(Show show) {
        shows.put(show.getShowId(), show);
    }

    @Override
    public Optional<Show> findById(String showId) {
        return Optional.ofNullable(shows.get(showId));
    }

    @Override
    public List<Show> findByMovieId(String movieId) {
        return shows.values().stream()
                .filter(show -> show.getMovieId().equals(movieId))
                .toList();
    }
}
