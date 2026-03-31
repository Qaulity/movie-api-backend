package dev.damien.movies;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.util.List;

// Service layer for review business logic
@Service
public class ReviewService {
    @Autowired
    private ReviewRepository reviewRepository;
    @Autowired
    private MongoTemplate mongoTemplate; // Lower-level MongoDB access for complex queries

    public Review createReview(String reviewBody, String imdbId, String userId, String userEmail) {
        // Insert the new review document into the "reviews" collection
        Review review = reviewRepository.insert(new Review(reviewBody, userId, userEmail));

        // Push the review reference into the movie's reviewIds array
        // This links the review to its movie using MongoTemplate for the atomic $push operation
        mongoTemplate.update(Movie.class)
                .matching(Criteria.where("imdbId").is(imdbId))
                .apply(new Update().push("reviewIds").value(review))
                .first();

        return review;
    }

    // Get all reviews written by a specific user
    public List<Review> getReviewsByUserId(String userId) {
        return reviewRepository.findByUserId(userId);
    }

    // Get all reviews in the database
    public List<Review> getAllReviews() {
        return reviewRepository.findAll();
    }
}
