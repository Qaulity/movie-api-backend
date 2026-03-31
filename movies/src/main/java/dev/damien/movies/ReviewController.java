package dev.damien.movies;

import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

// REST controller for review endpoints - all routes require JWT authentication
@RestController
@RequestMapping("/api/v1/reviews")
@CrossOrigin(origins = "http://localhost:3000", allowCredentials = "true")
public class ReviewController {
    @Autowired
    private ReviewService reviewService;
    @Autowired
    private dev.damien.movies.User.UserRepository userRepository;

    // POST /api/v1/reviews - create a review tied to the authenticated user
    // Authentication object is injected by Spring Security from the SecurityContext (set by JwtAuthFilter)
    @PostMapping
    public ResponseEntity<Review> createReview(@RequestBody Map<String, String> payload,
                                               Authentication auth) {
        // auth.getName() returns the "sub" claim from JWT, which is the user's MongoDB _id
        String userId = auth.getName();

        // Look up user in DB to get their email for denormalization on the review
        var user = userRepository.findById(userId);
        String userEmail = user.map(dev.damien.movies.User.User::getEmail).orElse("Unknown");

        Review review = reviewService.createReview(
                payload.get("reviewBody"),
                payload.get("imdbId"),
                userId,
                userEmail
        );

        return new ResponseEntity<>(review, HttpStatus.CREATED);
    }

    // GET /api/v1/reviews/user/{userId} - get all reviews by a specific user ID
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Review>> getReviewsByUser(@PathVariable String userId) {
        List<Review> reviews = reviewService.getReviewsByUserId(userId);
        return ResponseEntity.ok(reviews);
    }

    // GET /api/v1/reviews/my-reviews - get reviews for the currently authenticated user
    @GetMapping("/my-reviews")
    public ResponseEntity<List<Review>> getMyReviews(Authentication auth) {
        String userId = auth.getName(); // Extract user ID from JWT
        List<Review> reviews = reviewService.getReviewsByUserId(userId);
        return ResponseEntity.ok(reviews);
    }
}
