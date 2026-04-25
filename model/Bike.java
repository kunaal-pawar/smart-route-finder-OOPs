package model;

/**
 * Bike subclass demonstrating INHERITANCE.
 */
public class Bike extends Vehicle {

    public Bike(String fuelType, Double customMileage) {
        super("bike", fuelType, customMileage);
    }

    @Override
    protected int resolveSpeed() {
        return 50;
    }

    @Override
    protected String resolveFuelType() {
        return "Petrol";
    }

    @Override
    protected double resolveMileage() {
        return 50.0;
    }

    @Override
    public boolean canTravel(String roadType) {
        return true;
    }
}

