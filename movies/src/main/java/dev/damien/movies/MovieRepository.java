package dev.damien.movies;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

// Spring Data MongoDB repository - provides CRUD operations for Movie documents automatically
// MongoRepository<Movie, ObjectId> = entity type and its primary key type
@Repository
public interface MovieRepository extends MongoRepository<Movie, ObjectId> {
    // Spring Data derives the query from the method name: db.movies.find({ imdbId: value })
    Optional<Movie> findMovieByImdbId(String imbdId);
}
