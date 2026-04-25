package server;

import com.sun.net.httpserver.*;
import model.*;
import service.*;
import strategy.*;
import org.json.*;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/**
 * Lightweight Java HTTP Server that serves the frontend and handles all backend logic.
 * This eliminates direct JS dependency on external APIs — all routing/geocoding is done in Java.
 */
public class RouteFinderServer {

    private static final int PORT = 8080;
    private static final GeocodingService geocodingService = new NominatimGeocodingService();
    private static final RoutingService routingService = new OsrmRoutingService();

    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);

        // Serve static files (HTML, CSS, JS)
        server.createContext("/", new StaticFileHandler());

        // API endpoint for finding routes (all logic in Java)
        server.createContext("/api/find", new RouteApiHandler());

        // API endpoint for saved routes
        server.createContext("/api/saved", new SavedRoutesHandler());

        server.setExecutor(null);
        server.start();

        System.out.println("========================================");
        System.out.println("  Smart Route Finder Server Started!    ");
        System.out.println("  Open: http://localhost:" + PORT);
        System.out.println("========================================");
    }

    /**
     * Handles /api/find — ALL logic happens here in Java.
     * Frontend just sends JSON input and receives JSON output.
     */
    static class RouteApiHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            // Enable CORS
            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "POST, OPTIONS");
            exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");

            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            if (!"POST".equals(exchange.getRequestMethod())) {
                sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
                return;
            }

            try {
                // Read JSON request body
                String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                JSONObject req = new JSONObject(body);

                String sourceName = req.optString("source", "");
                String destName = req.optString("destination", "");
                String vehicleType = req.optString("vehicleType", "car");
                String fuelType = req.optString("fuelType", null);
                if (fuelType != null && fuelType.isEmpty()) fuelType = null;
                Double customMileage = req.has("customMileage") ? req.getDouble("customMileage") : null;
                boolean enableFuel = req.optBoolean("enableFuel", false);
                String strategyName = req.optString("strategy", "cheapest");

                // === ALL BACKEND LOGIC IN JAVA ===
                Vehicle vehicle = VehicleFactory.createVehicle(vehicleType, fuelType, customMileage);
                FuelCalculator fuelCalculator = enableFuel
                        ? new FuelCalculatorImpl(vehicle.getMileage(), vehicle.getFuelPrice(), vehicle.getFuelType())
                        : null;

                // Geocoding (Java)
                Location sourceLoc = geocodingService.geocode(sourceName);
                Location destLoc = geocodingService.geocode(destName);

                // Routing (Java)
                List<Route> routes = routingService.getRoutes(
                        sourceLoc.getLatitude(), sourceLoc.getLongitude(),
                        destLoc.getLatitude(), destLoc.getLongitude()
                );

                // Cost Calculation (Java)
                RouteManager routeManager = new RouteManager();
                for (Route route : routes) {
                    double fuelCost = 0.0;
                    if (fuelCalculator != null) {
                        fuelCost = fuelCalculator.calculateFuelCost(route.getDistance());
                    }
                    route.calculateTotalCost(fuelCost);
                    routeManager.addRoute(route);
                }

                // Classification (Java)
                Route shortest = new ShortestRouteStrategy().selectBestRoute(routes);
                Route fastest = new FastestRouteStrategy().selectBestRoute(routes);
                Route cheapest = new CheapestRouteStrategy().selectBestRoute(routes);

                for (Route route : routes) {
                    StringBuilder tags = new StringBuilder();
                    if (route == shortest) tags.append("Shortest");
                    if (route == fastest) {
                        if (tags.length() > 0) tags.append(" & ");
                        tags.append("Fastest");
                    }
                    if (route == cheapest) {
                        if (tags.length() > 0) tags.append(" & ");
                        tags.append("Most Efficient");
                    }
                    route.setRouteType(tags.length() > 0 ? tags.toString() : "Alternative Route");
                }

                // Strategy Selection (Java Polymorphism)
                RouteSelectionStrategy strategy;
                switch (strategyName.toLowerCase()) {
                    case "shortest": strategy = new ShortestRouteStrategy(); break;
                    case "fastest": strategy = new FastestRouteStrategy(); break;
                    case "fuel": strategy = new FuelEfficientRouteStrategy(); break;
                    default: strategy = new CheapestRouteStrategy(); break;
                }
                routeManager.setStrategy(strategy);
                Route bestRoute = routeManager.getBestRoute();

                // Build JSON response
                JSONObject response = new JSONObject();
                response.put("success", true);

                JSONObject sourceJson = new JSONObject();
                sourceJson.put("name", sourceLoc.getName());
                sourceJson.put("lat", sourceLoc.getLatitude());
                sourceJson.put("lng", sourceLoc.getLongitude());
                response.put("source", sourceJson);

                JSONObject destJson = new JSONObject();
                destJson.put("name", destLoc.getName());
                destJson.put("lat", destLoc.getLatitude());
                destJson.put("lng", destLoc.getLongitude());
                response.put("destination", destJson);

                JSONObject vehicleJson = new JSONObject();
                vehicleJson.put("type", vehicle.getVehicleType());
                vehicleJson.put("fuelType", vehicle.getFuelType());
                vehicleJson.put("mileage", vehicle.getMileage());
                vehicleJson.put("fuelPrice", vehicle.getFuelPrice());
                response.put("vehicle", vehicleJson);

                JSONArray routesArray = new JSONArray();
                for (Route r : routeManager.getSortedRoutes("cost")) {
                    RouteSummary s = r.getSummary();
                    JSONObject routeObj = new JSONObject();
                    routeObj.put("type", s.getType());
                    routeObj.put("name", s.getName());
                    routeObj.put("distance", s.getDistance());
                    routeObj.put("time", s.getTime());
                    routeObj.put("adjustedTime", s.getAdjustedTime());
                    routeObj.put("trafficLevel", s.getTrafficLevel());
                    routeObj.put("cost", s.getCost());
                    routeObj.put("fuelCost", s.getFuelCost());
                    routeObj.put("totalCost", s.getTotalCost());
                    routeObj.put("isBest", r == bestRoute);

                    // Coordinates for map rendering
                    JSONArray coordsArray = new JSONArray();
                    for (double[] coord : r.getCoordinates()) {
                        JSONArray point = new JSONArray();
                        point.put(coord[0]);
                        point.put(coord[1]);
                        coordsArray.put(point);
                    }
                    routeObj.put("coordinates", coordsArray);
                    routesArray.put(routeObj);
                }
                response.put("routes", routesArray);

                if (fuelCalculator != null && bestRoute != null) {
                    FuelDetails fd = fuelCalculator.getDetails(bestRoute.getDistance());
                    JSONObject fuelJson = new JSONObject();
                    fuelJson.put("fuelType", fd.getFuelType());
                    fuelJson.put("mileage", fd.getMileage());
                    fuelJson.put("fuelNeeded", fd.getFuelNeeded());
                    fuelJson.put("fuelCost", fd.getFuelCost());
                    fuelJson.put("warning", fd.getWarning());
                    response.put("fuelDetails", fuelJson);
                }

                sendJson(exchange, 200, response.toString());

            } catch (Exception e) {
                JSONObject error = new JSONObject();
                error.put("success", false);
                error.put("error", e.getMessage());
                sendJson(exchange, 500, error.toString());
            }
        }
    }

    /**
     * Handles /api/saved — stores/retrieves saved routes in memory.
     */
    static class SavedRoutesHandler implements HttpHandler {
        private static final List<JSONObject> savedRoutes = new ArrayList<>();

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
            exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");

            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            if ("GET".equals(exchange.getRequestMethod())) {
                JSONArray arr = new JSONArray(savedRoutes);
                // Return reversed (newest first)
                JSONArray reversed = new JSONArray();
                for (int i = arr.length() - 1; i >= 0; i--) {
                    reversed.put(arr.get(i));
                }
                sendJson(exchange, 200, reversed.toString());
            } else if ("POST".equals(exchange.getRequestMethod())) {
                String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                JSONObject route = new JSONObject(body);
                route.put("id", System.currentTimeMillis());
                route.put("timestamp", new java.util.Date().toString());
                savedRoutes.add(route);
                sendJson(exchange, 200, "{\"success\":true}");
            } else if ("DELETE".equals(exchange.getRequestMethod())) {
                savedRoutes.clear();
                sendJson(exchange, 200, "{\"success\":true}");
            } else {
                sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
            }
        }
    }

    /**
     * Serves static files (HTML, CSS, JS) from the project root.
     */
    static class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            if (path.equals("/")) path = "/index.html";

            // Security: prevent directory traversal
            if (path.contains("..")) {
                sendResponse(exchange, 403, "Forbidden", "text/plain");
                return;
            }

            File file = new File("." + path);
            if (!file.exists() || file.isDirectory()) {
                // If file not found, serve index.html (for SPA behavior)
                file = new File("./index.html");
                if (!file.exists()) {
                    sendResponse(exchange, 404, "Not Found", "text/plain");
                    return;
                }
            }

            String contentType = getContentType(path);
            byte[] content = Files.readAllBytes(file.toPath());

            exchange.getResponseHeaders().set("Content-Type", contentType);
            exchange.sendResponseHeaders(200, content.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(content);
            }
        }
    }

    private static void sendJson(HttpExchange exchange, int status, String json) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static void sendResponse(HttpExchange exchange, int status, String body, String contentType) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", contentType);
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static String getContentType(String path) {
        if (path.endsWith(".html")) return "text/html; charset=UTF-8";
        if (path.endsWith(".css")) return "text/css; charset=UTF-8";
        if (path.endsWith(".js")) return "application/javascript; charset=UTF-8";
        if (path.endsWith(".json")) return "application/json; charset=UTF-8";
        if (path.endsWith(".png")) return "image/png";
        if (path.endsWith(".jpg") || path.endsWith(".jpeg")) return "image/jpeg";
        return "application/octet-stream";
    }
}

