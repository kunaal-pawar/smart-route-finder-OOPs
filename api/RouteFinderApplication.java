package api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Spring Boot Application entry point.
 * This class bootstraps the REST API backend.
 *
 * To run this API bridge:
 * 1. Add Spring Boot dependencies (spring-boot-starter-web)
 * 2. Run: mvn spring-boot:run  OR  ./gradlew bootRun
 * 3. The backend will be available at http://localhost:8080
 *
 * Frontend Integration:
 * - The frontend (HTML/JS) can call endpoints like:
 *   POST /api/routes/find
 * - Use fetch() or axios in JavaScript to send JSON requests/receive JSON responses.
 */
@SpringBootApplication(scanBasePackages = {"api", "controller", "service", "model", "strategy"})
public class RouteFinderApplication {
    public static void main(String[] args) {
        SpringApplication.run(RouteFinderApplication.class, args);
    }
}

