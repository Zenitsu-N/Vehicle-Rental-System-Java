/**
 * Bike.java
 * Subclass of Vehicle representing a Bike.
 * Uses a flat daily rate for the rental cost.
 */
public class Bike extends Vehicle {

    /**
     * Constructor for Bike.
     */
    public Bike(String vehicleId, String model, double baseRate, boolean isAvailable) {
        super(vehicleId, model, baseRate, isAvailable);
    }

    /**
     * Overrides calculateRentalAmount to use a flat daily rate.
     * Formula: baseRate * days
     */
    @Override
    public double calculateRentalAmount(int days) {
        if (days <= 0) {
            return 0.0;
        }
        return getBaseRate() * days;
    }
}
