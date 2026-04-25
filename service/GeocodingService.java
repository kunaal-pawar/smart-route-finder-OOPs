package service;

import model.Location;

/**
 * Interface for geocoding operations (converting place names to coordinates).
 * Demonstrates ABSTRACTION.
 */
public interface GeocodingService {
    Location geocode(String locationName) throws Exception;
}

