package model;

import java.util.List;

/**
 * Route entity demonstrating ENCAPSULATION.
 * Mirrors the JavaScript Route class logic.
 */
public class Route {
    private double distance;       // km
    private double duration;       // minutes
    private String routeName;
    private List<double[]> coordinates; // [lat, lng] pairs
    private String routeType;
    private double trafficLevel;   // 0.0 - 1.0
    private double cost;           // base cost
    private double fuelCost;
    private double totalCost;

    public Route(double distance, double duration, String routeName, List<double[]> coordinates) {
        this.distance = distance;
        this.duration = duration;
        this.routeName = routeName;
        this.coordinates = coordinates;
        this.routeType = "Route";
        // Simulate traffic: duration (min) > distance (km) implies heavier traffic
        this.trafficLevel = Math.min(Math.max((this.duration / this.distance) * 0.1, 0.05), 0.5);
        this.cost = 0.0;
        this.fuelCost = 0.0;
        this.totalCost = 0.0;
    }

    public double getAdjustedTime() {
        double trafficMultiplier = 1.0 + (this.trafficLevel * 2.0);
        return this.duration * trafficMultiplier;
    }

    public String getAdjustedTimeFormatted() {
        double adjustedMinutes = getAdjustedTime();
        int hours = (int) (adjustedMinutes / 60);
        int minutes = (int) Math.round(adjustedMinutes % 60);
        if (hours == 0) return minutes + " min";
        if (minutes == 0) return hours + " hr";
        return hours + " hr " + minutes + " min";
    }

    public String getTimeFormatted() {
        int hours = (int) (this.duration / 60);
        int minutes = (int) Math.round(this.duration % 60);
        if (hours == 0) return minutes + " min";
        if (minutes == 0) return hours + " hr";
        return hours + " hr " + minutes + " min";
    }

    public double calculateCost() {
        double baseCost = this.distance * 5.0;
        double trafficCost = this.distance * this.trafficLevel * 10.0;
        this.cost = baseCost + trafficCost;
        return this.cost;
    }

    public double calculateTotalCost(double fuelCost) {
        this.fuelCost = fuelCost;
        this.totalCost = calculateCost() + fuelCost;
        return this.totalCost;
    }

    public boolean isWithinRange(double maxRange) {
        return this.distance <= maxRange;
    }

    public RouteSummary getSummary() {
        return new RouteSummary(
            this.routeType,
            this.routeName,
            String.format("%.2f", this.distance),
            getTimeFormatted(),
            getAdjustedTimeFormatted(),
            String.format("%.0f%%", this.trafficLevel * 100),
            String.format("%.2f", this.cost),
            String.format("%.2f", this.fuelCost),
            String.format("%.2f", this.totalCost)
        );
    }

    // ---- Getters and Setters ----
    public double getDistance() { return distance; }
    public void setDistance(double distance) { this.distance = distance; }

    public double getDuration() { return duration; }
    public void setDuration(double duration) { this.duration = duration; }

    public String getRouteName() { return routeName; }
    public void setRouteName(String routeName) { this.routeName = routeName; }

    public List<double[]> getCoordinates() { return coordinates; }
    public void setCoordinates(List<double[]> coordinates) { this.coordinates = coordinates; }

    public String getRouteType() { return routeType; }
    public void setRouteType(String routeType) { this.routeType = routeType; }

    public double getTrafficLevel() { return trafficLevel; }
    public void setTrafficLevel(double trafficLevel) { this.trafficLevel = trafficLevel; }

    public double getCost() { return cost; }
    public void setCost(double cost) { this.cost = cost; }

    public double getFuelCost() { return fuelCost; }
    public void setFuelCost(double fuelCost) { this.fuelCost = fuelCost; }

    public double getTotalCost() { return totalCost; }
    public void setTotalCost(double totalCost) { this.totalCost = totalCost; }
}

