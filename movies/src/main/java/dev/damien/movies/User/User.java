package dev.damien.movies.User;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

// Maps to the "users" collection in MongoDB
@Document("users")
public class User {
    @Id // MongoDB auto-generates this as a unique string ID
    private String id;

    @Indexed(unique = true) // Creates a unique index on email - prevents duplicate registrations at DB level
    private String email;

    private String passwordHash;   // BCrypt hash - never store raw passwords
    private String role = "USER";  // Default role; can be USER or ADMIN

    // Manual getters/setters (no Lombok on this class to keep User model explicit)

    public String getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getRole() {
        return role;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
