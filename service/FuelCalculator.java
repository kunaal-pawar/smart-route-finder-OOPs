package service;

import model.FuelDetails;

/**
 * Interface for fuel calculation logic.
 * Demonstrates ABSTRACTION.
 */
public interface FuelCalculator {
    double calculateFuelNeeded(double distance);
    double calculateFuelCost(double distance);
    FuelDetails getDetails(double distance);
    String getFuelType();
    double getMileage();
    double getPrice();
}

