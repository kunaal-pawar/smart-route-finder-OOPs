package model;

/**
 * Encapsulated POJO holding fuel calculation details.
 */
public class FuelDetails {
    private String fuelType;
    private String mileage;
    private String fuelPrice;
    private String fuelNeeded;
    private String fuelCost;
    private String warning;

    public FuelDetails(String fuelType, String mileage, String fuelPrice,
                       String fuelNeeded, String fuelCost, String warning) {
        this.fuelType = fuelType;
        this.mileage = mileage;
        this.fuelPrice = fuelPrice;
        this.fuelNeeded = fuelNeeded;
        this.fuelCost = fuelCost;
        this.warning = warning;
    }

    public String getFuelType() { return fuelType; }
    public void setFuelType(String fuelType) { this.fuelType = fuelType; }

    public String getMileage() { return mileage; }
    public void setMileage(String mileage) { this.mileage = mileage; }

    public String getFuelPrice() { return fuelPrice; }
    public void setFuelPrice(String fuelPrice) { this.fuelPrice = fuelPrice; }

    public String getFuelNeeded() { return fuelNeeded; }
    public void setFuelNeeded(String fuelNeeded) { this.fuelNeeded = fuelNeeded; }

    public String getFuelCost() { return fuelCost; }
    public void setFuelCost(String fuelCost) { this.fuelCost = fuelCost; }

    public String getWarning() { return warning; }
    public void setWarning(String warning) { this.warning = warning; }

    @Override
    public String toString() {
        return "FuelDetails{" +
                "fuelType='" + fuelType + '\'' +
                ", mileage='" + mileage + '\'' +
                ", fuelPrice='" + fuelPrice + '\'' +
                ", fuelNeeded='" + fuelNeeded + '\'' +
                ", fuelCost='" + fuelCost + '\'' +
                ", warning='" + warning + '\'' +
                '}';
    }
}

