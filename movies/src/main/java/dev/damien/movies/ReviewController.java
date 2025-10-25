package dev.damien.movies;

import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/reviews")
@CrossOrigin(origins = "http://localhost:3000", allowCredentials = "true")
public class ReviewController {
    @Autowired
    private ReviewService reviewService;
    @Autowired
    private dev.damien.movies.User.UserRepository userRepository;

    @PostMapping
    public ResponseEntity<Review> createReview(@RequestBody Map<String, String> payload,
                                               Authentication auth) {
        // Get user ID from JWT token (this is a String)
        String userId = auth.getName(); // This is the "sub" claim from JWT

        // Fetch user from database to get email
        var user = userRepository.findById(userId);
        String userEmail = user.map(dev.damien.movies.User.User::getEmail).orElse("Unknown");

        Review review = reviewService.createReview(
                payload.get("reviewBody"),
                payload.get("imdbId"),
                userId,  // Store as string in review
                userEmail
        );

        return new ResponseEntity<>(review, HttpStatus.CREATED);
    }

    // Get all reviews by a specific user
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Review>> getReviewsByUser(@PathVariable String userId) {
        List<Review> reviews = reviewService.getReviewsByUserId(userId);
        return ResponseEntity.ok(reviews);
    }

    // Get current user's reviews
    @GetMapping("/my-reviews")
    public ResponseEntity<List<Review>> getMyReviews(Authentication auth) {
        String userId = auth.getName();
        List<Review> reviews = reviewService.getReviewsByUserId(userId);
        return ResponseEntity.ok(reviews);
    }
}