package service;

import model.Route;
import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;

/**
 * Concrete implementation using OSRM (Open Source Routing Machine) API.
 */
public class OsrmRoutingService implements RoutingService {
    private final HttpClient httpClient;

    public OsrmRoutingService() {
        this.httpClient = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
    }

    @Override
    public List<Route> getRoutes(double sourceLat, double sourceLng, double destLat, double destLng) throws Exception {
        String url = String.format(
            "https://router.project-osrm.org/route/v1/driving/%f,%f;%f,%f?overview=full&geometries=geojson&alternatives=true",
            sourceLng, sourceLat, destLng, destLat
        );

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new RuntimeException("Routing service error: HTTP " + response.statusCode());
        }

        JSONObject json = new JSONObject(response.body());
        String code = json.optString("code", "");
        if (!"Ok".equals(code)) {
            throw new RuntimeException("Could not find route");
        }

        List<Route> routes = new ArrayList<>();
        JSONArray routeArray = json.getJSONArray("routes");

        for (int i = 0; i < routeArray.length(); i++) {
            JSONObject routeObj = routeArray.getJSONObject(i);
            double distanceKm = routeObj.getDouble("distance") / 1000.0;
            double durationMin = routeObj.getDouble("duration") / 60.0;

            JSONObject geometry = routeObj.getJSONObject("geometry");
            JSONArray coordsArray = geometry.getJSONArray("coordinates");
            List<double[]> coordinates = new ArrayList<>();
            for (int j = 0; j < coordsArray.length(); j++) {
                JSONArray point = coordsArray.getJSONArray(j);
                coordinates.add(new double[]{point.getDouble(1), point.getDouble(0)}); // [lat, lng]
            }

            String name = "Alternative Route " + (i + 1);
            JSONArray legs = routeObj.optJSONArray("legs");
            if (legs != null && legs.length() > 0) {
                String summary = legs.getJSONObject(0).optString("summary", "");
                if (!summary.trim().isEmpty()) {
                    name = summary;
                }
            }

            routes.add(new Route(distanceKm, durationMin, name, coordinates));
        }

        return routes;
    }
}

