package dev.damien.movies;

import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "reviews")

public class Review {
    private ObjectId id;
    private String body;

    // User information
    private String userId;        // The user's MongoDB _id
    private String userEmail;     // The user's email to display

    // Metadata
    private LocalDateTime created;

    // Constructor for creating new reviews
    public Review(String body, String userId, String userEmail) {
        this.body = body;
        this.userId = userId;
        this.userEmail = userEmail;
        this.created = LocalDateTime.now();
    }
}
