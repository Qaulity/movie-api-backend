package dev.damien.movies;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewRepository extends MongoRepository<Review, ObjectId> {
    // Find all reviews by a specific user
    List<Review> findByUserId(String userId);

    // Find reviews by user email (optional)
    List<Review> findByUserEmail(String userEmail);
}
