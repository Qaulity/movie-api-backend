package dev.damien.movies.User;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

// Spring Data repository for User documents - key type is String (MongoDB ObjectId stored as string)
public interface UserRepository extends MongoRepository<User, String> {
    // Derived query: db.users.find({ email: value }) - used for login lookup and duplicate check
    Optional<User> findByEmail(String email);
}
