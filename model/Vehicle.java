package model;

/**
 * Abstract base class representing a Vehicle.
 * Demonstrates ABSTRACTION and ENCAPSULATION.
 */
public abstract class Vehicle {
    private String vehicleType;
    private int speed;
    private String fuelType;
    private double mileage;
    private double fuelPrice;
    private double maxRange;

    public Vehicle(String vehicleType, String fuelType, Double customMileage) {
        this.vehicleType = vehicleType;
        this.speed = resolveSpeed();
        this.fuelType = (fuelType != null && !fuelType.isEmpty()) ? fuelType : resolveFuelType();
        this.mileage = (customMileage != null) ? customMileage : resolveMileage();
        this.fuelPrice = resolveFuelPrice();
        this.maxRange = "ev".equalsIgnoreCase(vehicleType) ? 350.0 : Double.POSITIVE_INFINITY;
    }

    // ---- Abstract methods (must be implemented by subclasses) ----
    protected abstract int resolveSpeed();
    protected abstract String resolveFuelType();
    protected abstract double resolveMileage();
    public abstract boolean canTravel(String roadType);

    // ---- Common behavior ----
    private double resolveFuelPrice() {
        String ft = fuelType != null ? fuelType.toLowerCase() : "petrol";
        switch (ft) {
            case "diesel": return 95.0;
            case "cng": return 85.0;
            case "electric": return 9.0;
            case "petrol":
            default: return 105.0;
        }
    }

    public double getTrafficFactor() {
        switch (vehicleType) {
            case "bike": return 0.7;
            case "truck": return 1.3;
            case "car":
            case "ev":
            default: return 1.0;
        }
    }

    // ---- Getters and Setters (ENCAPSULATION) ----
    public String getVehicleType() { return vehicleType; }
    public void setVehicleType(String vehicleType) { this.vehicleType = vehicleType; }

    public int getSpeed() { return speed; }
    public void setSpeed(int speed) { this.speed = speed; }

    public String getFuelType() { return fuelType; }
    public void setFuelType(String fuelType) { this.fuelType = fuelType; }

    public double getMileage() { return mileage; }
    public void setMileage(double mileage) { this.mileage = mileage; }

    public double getFuelPrice() { return fuelPrice; }
    public void setFuelPrice(double fuelPrice) { this.fuelPrice = fuelPrice; }

    public double getMaxRange() { return maxRange; }
    public void setMaxRange(double maxRange) { this.maxRange = maxRange; }

    @Override
    public String toString() {
        return vehicleType + " (" + fuelType + ")";
    }
}

