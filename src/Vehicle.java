/**
 * Vehicle.java
 * Abstract base class representing a generic vehicle in the rental system.
 * Follows encapsulation by using private fields and public getters/setters.
 */
public abstract class Vehicle {
    private String vehicleId;
    private String model;
    private double baseRate;
    private boolean isAvailable;

    /**
     * Parameterized Constructor to initialize vehicle properties.
     */
    public Vehicle(String vehicleId, String model, double baseRate, boolean isAvailable) {
        this.vehicleId = vehicleId;
        this.model = model;
        this.baseRate = baseRate;
        this.isAvailable = isAvailable;
    }

    // Getters and Setters

    public String getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(String vehicleId) {
        this.vehicleId = vehicleId;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public double getBaseRate() {
        return baseRate;
    }

    public void setBaseRate(double baseRate) {
        this.baseRate = baseRate;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public void setAvailable(boolean available) {
        isAvailable = available;
    }

    /**
     * Abstract method to calculate rental cost.
     * Concrete subclasses must implement their specific rate logic.
     *
     * @param days The number of days for the rental.
     * @return The total rental cost.
     */
    public abstract double calculateRentalAmount(int days);
}
