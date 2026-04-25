package model;

/**
 * Immutable-style summary object for a Route.
 */
public class RouteSummary {
    private final String type;
    private final String name;
    private final String distance;
    private final String time;
    private final String adjustedTime;
    private final String trafficLevel;
    private final String cost;
    private final String fuelCost;
    private final String totalCost;

    public RouteSummary(String type, String name, String distance, String time,
                        String adjustedTime, String trafficLevel, String cost,
                        String fuelCost, String totalCost) {
        this.type = type;
        this.name = name;
        this.distance = distance;
        this.time = time;
        this.adjustedTime = adjustedTime;
        this.trafficLevel = trafficLevel;
        this.cost = cost;
        this.fuelCost = fuelCost;
        this.totalCost = totalCost;
    }

    public String getType() { return type; }
    public String getName() { return name; }
    public String getDistance() { return distance; }
    public String getTime() { return time; }
    public String getAdjustedTime() { return adjustedTime; }
    public String getTrafficLevel() { return trafficLevel; }
    public String getCost() { return cost; }
    public String getFuelCost() { return fuelCost; }
    public String getTotalCost() { return totalCost; }

    @Override
    public String toString() {
        return "RouteSummary{" +
                "type='" + type + '\'' +
                ", name='" + name + '\'' +
                ", distance='" + distance + '\'' +
                ", time='" + time + '\'' +
                ", adjustedTime='" + adjustedTime + '\'' +
                ", trafficLevel='" + trafficLevel + '\'' +
                ", cost='" + cost + '\'' +
                ", fuelCost='" + fuelCost + '\'' +
                ", totalCost='" + totalCost + '\'' +
                '}';
    }
}

