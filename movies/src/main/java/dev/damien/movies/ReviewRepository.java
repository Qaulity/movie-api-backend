package dev.damien.movies;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

// Spring Data repository for Review documents - provides built-in CRUD + custom query methods
@Repository
public interface ReviewRepository extends MongoRepository<Review, ObjectId> {
    // Derived query: db.reviews.find({ userId: value })
    List<Review> findByUserId(String userId);

    // Derived query: db.reviews.find({ userEmail: value })
    List<Review> findByUserEmail(String userEmail);
}
