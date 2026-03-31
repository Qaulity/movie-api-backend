package dev.damien.movies;

import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

// REST controller - handles HTTP requests for movie endpoints
@RestController
@RequestMapping("/api/v1/movies") // Base path for all endpoints in this controller
@CrossOrigin(origins = "http://localhost:3000", allowCredentials = "true")
public class MovieController {
    @Autowired
    private MovieService movieService;

    // GET /api/v1/movies - returns all movies with 200 OK
    @GetMapping
    public ResponseEntity<List<Movie>> allMovies() {
        return new ResponseEntity<List<Movie>>(movieService.allMovies(), HttpStatus.OK);
    }

    // GET /api/v1/movies/{imdbId} - returns a single movie by IMDB ID
    // @PathVariable extracts the imdbId from the URL path
    @GetMapping("/{imdbId}")
    public ResponseEntity<Optional<Movie>> getSingleMovie(@PathVariable String imdbId) {
        return new ResponseEntity<Optional<Movie>>(movieService.singleMovie(imdbId), HttpStatus.OK);
    }
}
