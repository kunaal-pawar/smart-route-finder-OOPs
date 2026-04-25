package service;

import model.Route;
import java.util.List;

/**
 * Interface for routing operations (finding paths between coordinates).
 * Demonstrates ABSTRACTION.
 */
public interface RoutingService {
    List<Route> getRoutes(double sourceLat, double sourceLng, double destLat, double destLng) throws Exception;
}

