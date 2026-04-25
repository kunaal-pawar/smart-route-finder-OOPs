package model;

/**
 * Car subclass demonstrating INHERITANCE.
 */
public class Car extends Vehicle {

    public Car(String fuelType, Double customMileage) {
        super("car", fuelType, customMileage);
    }

    @Override
    protected int resolveSpeed() {
        return 60;
    }

    @Override
    protected String resolveFuelType() {
        return "Petrol";
    }

    @Override
    protected double resolveMileage() {
        return 12.0;
    }

    @Override
    public boolean canTravel(String roadType) {
        return true;
    }
}

