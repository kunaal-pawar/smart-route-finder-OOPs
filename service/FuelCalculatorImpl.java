package service;

import model.FuelDetails;

/**
 * Concrete implementation of FuelCalculator.
 * Mirrors the JavaScript FuelCalculator logic.
 */
public class FuelCalculatorImpl implements FuelCalculator {
    private double mileage;
    private double fuelPrice;
    private String fuelType;

    public FuelCalculatorImpl(double mileage, double fuelPrice, String fuelType) {
        this.mileage = mileage;
        this.fuelPrice = fuelPrice;
        this.fuelType = fuelType;
    }

    @Override
    public double calculateFuelNeeded(double distance) {
        if (mileage <= 0) {
            throw new IllegalArgumentException("Invalid mileage value");
        }
        return distance / mileage;
    }

    @Override
    public double calculateFuelCost(double distance) {
        double fuelNeeded = calculateFuelNeeded(distance);
        return fuelNeeded * fuelPrice;
    }

    @Override
    public FuelDetails getDetails(double distance) {
        double fuelNeeded = calculateFuelNeeded(distance);
        double fuelCost = calculateFuelCost(distance);
        String ftLower = fuelType.toLowerCase();
        boolean isEV = ftLower.equals("electric") || ftLower.equals("ev") || ftLower.equals("battery");
        String unit = isEV ? "kWh" : (ftLower.equals("cng") ? "kg" : "L");

        String rangeWarning = "";
        if (isEV && distance > 350) {
            rangeWarning = "⚠️ Range Warning: Distance exceeds battery capacity (350km). Plan for a charging stop.";
        }

        return new FuelDetails(
            fuelType,
            String.format("%.2f km/%s", mileage, unit),
            String.format("₹%.2f/%s", fuelPrice, unit),
            String.format("%.2f %s", fuelNeeded, unit),
            String.format("₹%.2f", fuelCost),
            rangeWarning
        );
    }

    @Override
    public String getFuelType() { return fuelType; }

    @Override
    public double getMileage() { return mileage; }

    @Override
    public double getPrice() { return fuelPrice; }
}

