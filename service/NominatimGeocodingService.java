package service;

import model.Location;
import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

/**
 * Concrete implementation using Nominatim OpenStreetMap API.
 */
public class NominatimGeocodingService implements GeocodingService {
    private final HttpClient httpClient;

    public NominatimGeocodingService() {
        this.httpClient = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
    }

    @Override
    public Location geocode(String locationName) throws Exception {
        String encoded = URLEncoder.encode(locationName, StandardCharsets.UTF_8);
        String url = "https://nominatim.openstreetmap.org/search?q=" + encoded + "&format=json&limit=1";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Accept-Language", "en")
                .header("User-Agent", "SmartRouteFinder/1.0")
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new RuntimeException("Geocoding service unavailable");
        }

        JSONArray data = new JSONArray(response.body());
        if (data.length() == 0) {
            throw new RuntimeException("Location not found: " + locationName);
        }

        JSONObject result = data.getJSONObject(0);
        double lat = Double.parseDouble(result.getString("lat"));
        double lon = Double.parseDouble(result.getString("lon"));
        String displayName = result.optString("display_name", locationName);

        return new Location(lat, lon, displayName);
    }
}

