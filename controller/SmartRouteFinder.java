package controller;

import model.*;
import service.*;
import strategy.*;

import java.util.List;
import java.util.Scanner;

/**
 * Main Controller (CLI Entry Point).
 * Ties together Models, Services, and Strategies to replicate JS functionality.
 */
public class SmartRouteFinder {

    public static void main(String[] args) {
        try {
            System.setOut(new java.io.PrintStream(System.out, true, "UTF-8"));
        } catch (Exception e) {
            // Ignore encoding setup failure
        }

        Scanner sc = new Scanner(System.in);

        System.out.println("========================================");
        System.out.println("      SMART ROUTE FINDER (JAVA)         ");
        System.out.println("========================================\n");

        // ---- Input ----
        System.out.print("Enter Source: ");
        String sourceName = sc.nextLine().trim();

        System.out.print("Enter Destination: ");
        String destName = sc.nextLine().trim();

        System.out.print("Vehicle (car/bike/truck/ev): ");
        String vehicleType = sc.nextLine().trim().toLowerCase();

        System.out.print("Fuel Type (Petrol/Diesel/CNG/Electric) [optional]: ");
        String fuelTypeInput = sc.nextLine().trim();
        String fuelType = fuelTypeInput.isEmpty() ? null : fuelTypeInput;

        System.out.print("Custom Mileage [optional]: ");
        String mileageInput = sc.nextLine().trim();
        Double customMileage = mileageInput.isEmpty() ? null : Double.parseDouble(mileageInput);

        System.out.print("Enable fuel calculation? (yes/no): ");
        boolean enableFuel = sc.nextLine().trim().equalsIgnoreCase("yes");

        // ---- Vehicle Creation (Factory + Inheritance) ----
        Vehicle vehicle = VehicleFactory.createVehicle(vehicleType, fuelType, customMileage);
        System.out.println("\nSelected Vehicle: " + vehicle);
        System.out.println("Speed: " + vehicle.getSpeed() + " km/h");
        System.out.println("Mileage: " + vehicle.getMileage() + " km/unit");
        System.out.println("Fuel Type: " + vehicle.getFuelType());
        System.out.println("Fuel Price: ₹" + vehicle.getFuelPrice());

        // ---- Services ----
        GeocodingService geocodingService = new NominatimGeocodingService();
        RoutingService routingService = new OsrmRoutingService();
        RouteManager routeManager = new RouteManager();
        FuelCalculator fuelCalculator = null;
        if (enableFuel) {
            fuelCalculator = new FuelCalculatorImpl(vehicle.getMileage(), vehicle.getFuelPrice(), vehicle.getFuelType());
        }

        try {
            // ---- Geocoding ----
            System.out.println("\nGeocoding locations...");
            Location sourceLoc = geocodingService.geocode(sourceName);
            Location destLoc = geocodingService.geocode(destName);
            System.out.println("Source: " + sourceLoc);
            System.out.println("Destination: " + destLoc);

            // ---- Routing ----
            System.out.println("\nFetching routes from OSRM...");
            List<Route> routes = routingService.getRoutes(
                sourceLoc.getLatitude(), sourceLoc.getLongitude(),
                destLoc.getLatitude(), destLoc.getLongitude()
            );

            if (routes.isEmpty()) {
                System.out.println("No routes found.");
                return;
            }

            // ---- Cost Calculation & Classification ----
            for (Route route : routes) {
                double fuelCost = 0.0;
                if (enableFuel && fuelCalculator != null) {
                    fuelCost = fuelCalculator.calculateFuelCost(route.getDistance());
                }
                route.calculateTotalCost(fuelCost);
                routeManager.addRoute(route);
            }

            // Classify routes (Shortest, Fastest, Cheapest)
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
                if (tags.length() > 0) {
                    route.setRouteType(tags.toString());
                } else {
                    route.setRouteType("Alternative Route");
                }
            }

            // ---- Display Results ----
            System.out.println("\n========================================");
            System.out.println("           ROUTE RESULTS                ");
            System.out.println("========================================");

            List<Route> sorted = routeManager.getSortedRoutes("cost");
            Route bestRoute = routeManager.getBestRoute();

            for (int i = 0; i < sorted.size(); i++) {
                Route r = sorted.get(i);
                boolean isBest = r == bestRoute;
                RouteSummary s = r.getSummary();

                System.out.println("\n--- Route " + (i + 1) + (isBest ? " ✨ BEST" : "") + " ---");
                System.out.println("Type: " + s.getType());
                System.out.println("Name: " + s.getName());
                System.out.println("Distance: " + s.getDistance() + " km");
                System.out.println("Time: " + s.getTime());
                System.out.println("Adjusted Time: " + s.getAdjustedTime());
                System.out.println("Traffic: " + s.getTrafficLevel());
                System.out.println("Base Cost: ₹" + s.getCost());
                System.out.println("Fuel Cost: ₹" + s.getFuelCost());
                System.out.println("Total Cost: ₹" + s.getTotalCost());
            }

            // ---- Fuel Details Panel ----
            if (enableFuel && fuelCalculator != null && bestRoute != null) {
                FuelDetails details = fuelCalculator.getDetails(bestRoute.getDistance());
                System.out.println("\n========================================");
                System.out.println("           FUEL DETAILS                 ");
                System.out.println("========================================");
                System.out.println("Vehicle: " + vehicle.getVehicleType() + " (" + details.getFuelType() + ")");
                System.out.println("Mileage: " + details.getMileage());
                System.out.println("Fuel Needed: " + details.getFuelNeeded());
                System.out.println("Total Fuel Cost: " + details.getFuelCost());
                if (!details.getWarning().isEmpty()) {
                    System.out.println("Warning: " + details.getWarning());
                }
            }

            System.out.println("\n========================================");
            System.out.println("   Thank you for using Smart Route Finder!");
            System.out.println("========================================");

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            sc.close();
        }
    }
}

