package model;

/**
 * ElectricVehicle subclass demonstrating INHERITANCE.
 */
public class ElectricVehicle extends Vehicle {

    public ElectricVehicle(Double customMileage) {
        super("ev", "Electric", customMileage);
    }

    @Override
    protected int resolveSpeed() {
        return 55;
    }

    @Override
    protected String resolveFuelType() {
        return "Electric";
    }

    @Override
    protected double resolveMileage() {
        return 6.0; // km per kWh
    }

    @Override
    public boolean canTravel(String roadType) {
        return true;
    }
}

