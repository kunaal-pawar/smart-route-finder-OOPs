package service;

import model.Vehicle;
import model.Car;
import model.Bike;
import model.Truck;
import model.ElectricVehicle;

/**
 * Factory class for creating Vehicle instances based on type string.
 * Demonstrates object creation abstraction.
 */
public class VehicleFactory {

    public static Vehicle createVehicle(String vehicleType, String fuelType, Double customMileage) {
        if (vehicleType == null) vehicleType = "car";
        switch (vehicleType.toLowerCase()) {
            case "bike":
                return new Bike(fuelType, customMileage);
            case "truck":
                return new Truck(fuelType, customMileage);
            case "ev":
            case "electric":
                return new ElectricVehicle(customMileage);
            case "car":
            default:
                return new Car(fuelType, customMileage);
        }
    }
}

