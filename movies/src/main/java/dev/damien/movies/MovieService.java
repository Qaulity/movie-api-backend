package dev.damien.movies;

import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

// Service layer - contains business logic, sits between controller and repository
@Service
public class MovieService {
    @Autowired // Spring injects the MovieRepository bean automatically
    private MovieRepository movieRepository;

    // Returns all movies from the database
    public List<Movie> allMovies() {
        return movieRepository.findAll();
    }

    // Finds a single movie by its IMDB ID, returns Optional (may or may not exist)
    public Optional<Movie> singleMovie(String imdbId) {
        return movieRepository.findMovieByImdbId(imdbId);
    }
}
