package exception;

/**
 * Custom unchecked exception for route finder domain errors.
 */
public class RouteFinderException extends RuntimeException {
    public RouteFinderException(String message) {
        super(message);
    }

    public RouteFinderException(String message, Throwable cause) {
        super(message, cause);
    }
}

