package dev.damien.movies;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;

import java.util.List;

// Maps to the "movies" collection in MongoDB
@Document(collection = "movies")
// Lombok annotations - auto-generate getters, setters, toString, equals, hashCode, and constructors
@Data
@AllArgsConstructor
@NoArgsConstructor

public class Movie {
    @Id // MongoDB primary key (_id field)
    private ObjectId id;
    private String imdbId;
    private String title;
    private String releaseDate;
    private String trailerLink;
    private String poster;
    private List<String> genres;
    private List<String> backdrops;
    @DocumentReference // Stores Review ObjectIds in MongoDB, but auto-fetches full Review objects when queried
    private List<Review> reviewIds;

}
