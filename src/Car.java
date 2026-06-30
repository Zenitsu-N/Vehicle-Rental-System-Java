/**
 * Car.java
 * Subclass of Vehicle representing a Car.
 * Adds a flat $15 insurance fee to the total rental cost.
 */
public class Car extends Vehicle {

    /**
     * Constructor for Car.
     */
    public Car(String vehicleId, String model, double baseRate, boolean isAvailable) {
        super(vehicleId, model, baseRate, isAvailable);
    }

    /**
     * Overrides calculateRentalAmount to add a flat $15 insurance fee to the total.
     * Formula: (baseRate * days) + 15.0
     */
    @Override
    public double calculateRentalAmount(int days) {
        if (days <= 0) {
            return 0.0;
        }
        return (getBaseRate() * days) + 15.0;
    }
}
