package model;

/**
 * Truck subclass demonstrating INHERITANCE.
 */
public class Truck extends Vehicle {

    public Truck(String fuelType, Double customMileage) {
        super("truck", fuelType, customMileage);
    }

    @Override
    protected int resolveSpeed() {
        return 40;
    }

    @Override
    protected String resolveFuelType() {
        return "Diesel";
    }

    @Override
    protected double resolveMileage() {
        return 8.0;
    }

    @Override
    public boolean canTravel(String roadType) {
        return !"narrow".equalsIgnoreCase(roadType);
    }
}

