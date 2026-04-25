package api;

import model.*;
import service.*;
import strategy.*;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST Controller exposing route-finding endpoints.
 * Acts as the API Bridge between the Java backend and the frontend.
 *
 * CORS is enabled so the frontend (running on a different port or file://)
 * can communicate with this backend.
 */
@RestController
@RequestMapping("/api/routes")
@CrossOrigin(origins = "*")
public class RouteController {

    private final GeocodingService geocodingService = new NominatimGeocodingService();
    private final RoutingService routingService = new OsrmRoutingService();

    /**
     * POST /api/routes/find
     * Request Body: {
     *   "source": "Pune",
     *   "destination": "Mumbai",
     *   "vehicleType": "car",
     *   "fuelType": "Petrol",
     *   "customMileage": 15.0,
     *   "enableFuel": true,
     *   "strategy": "cheapest"
     * }
     */
    @PostMapping("/find")
    public ResponseEntity<Map<String, Object>> findRoutes(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        try {
            String sourceName = (String) request.getOrDefault("source", "");
            String destName = (String) request.getOrDefault("destination", "");
            String vehicleType = (String) request.getOrDefault("vehicleType", "car");
            String fuelType = (String) request.get("fuelType");
            Double customMileage = request.get("customMileage") instanceof Number
                    ? ((Number) request.get("customMileage")).doubleValue() : null;
            boolean enableFuel = Boolean.parseBoolean(request.getOrDefault("enableFuel", "false").toString());
            String strategyName = (String) request.getOrDefault("strategy", "cheapest");

            // Build vehicle
            Vehicle vehicle = VehicleFactory.createVehicle(vehicleType, fuelType, customMileage);
            FuelCalculator fuelCalculator = enableFuel
                    ? new FuelCalculatorImpl(vehicle.getMileage(), vehicle.getFuelPrice(), vehicle.getFuelType())
                    : null;

            // Geocode
            Location sourceLoc = geocodingService.geocode(sourceName);
            Location destLoc = geocodingService.geocode(destName);

            // Route
            List<Route> routes = routingService.getRoutes(
                    sourceLoc.getLatitude(), sourceLoc.getLongitude(),
                    destLoc.getLatitude(), destLoc.getLongitude()
            );

            RouteManager routeManager = new RouteManager();
            for (Route route : routes) {
                double fuelCost = 0.0;
                if (fuelCalculator != null) {
                    fuelCost = fuelCalculator.calculateFuelCost(route.getDistance());
                }
                route.calculateTotalCost(fuelCost);
                routeManager.addRoute(route);
            }

            // Classify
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

            // Strategy selection
            RouteSelectionStrategy strategy;
            switch (strategyName.toLowerCase()) {
                case "shortest": strategy = new ShortestRouteStrategy(); break;
                case "fastest": strategy = new FastestRouteStrategy(); break;
                case "fuel":
                case "fuel_efficient": strategy = new FuelEfficientRouteStrategy(); break;
                case "cheapest":
                default: strategy = new CheapestRouteStrategy(); break;
            }
            routeManager.setStrategy(strategy);
            Route bestRoute = routeManager.getBestRoute();

            // Build response
            response.put("success", true);
            response.put("source", sourceLoc);
            response.put("destination", destLoc);
            response.put("vehicle", Map.of(
                    "type", vehicle.getVehicleType(),
                    "fuelType", vehicle.getFuelType(),
                    "mileage", vehicle.getMileage(),
                    "fuelPrice", vehicle.getFuelPrice()
            ));

            List<Map<String, Object>> routeList = new java.util.ArrayList<>();
            for (Route r : routeManager.getSortedRoutes("cost")) {
                RouteSummary s = r.getSummary();
                Map<String, Object> map = new HashMap<>();
                map.put("type", s.getType());
                map.put("name", s.getName());
                map.put("distance", s.getDistance());
                map.put("time", s.getTime());
                map.put("adjustedTime", s.getAdjustedTime());
                map.put("trafficLevel", s.getTrafficLevel());
                map.put("cost", s.getCost());
                map.put("fuelCost", s.getFuelCost());
                map.put("totalCost", s.getTotalCost());
                map.put("isBest", r == bestRoute);
                map.put("coordinates", r.getCoordinates());
                routeList.add(map);
            }
            response.put("routes", routeList);
            response.put("bestRoute", bestRoute != null ? bestRoute.getSummary() : null);

            if (fuelCalculator != null && bestRoute != null) {
                response.put("fuelDetails", fuelCalculator.getDetails(bestRoute.getDistance()));
            }

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}

