package dev.damien.movies;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Entry point - @SpringBootApplication enables auto-config, component scanning, and bean registration
@SpringBootApplication
public class MoviesApplication {

	public static void main(String[] args) {
		// Bootstraps the Spring context, starts embedded Tomcat on port 8080
		SpringApplication.run(MoviesApplication.class, args);
	}


}
