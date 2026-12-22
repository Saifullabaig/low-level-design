/**
 * A rentable car, keyed by its licence plate in {@link RentalSystem}.
 *
 * <p>Immutable. A car does not know whether it is free: that depends on the dates, so
 * {@link RentalSystem} works it out from the reservations.
 */
public class Car {
    private final String make;
    private final String model;
    private final int year;
    private final String licensePlate;
    private final double rentalPricePerDay;

    public Car(String make, String model, int year, String licensePlate, double rentalPricePerDay){
        this.make = make;
        this.model = model;
        this.year = year;
        this.licensePlate = licensePlate;
        this.rentalPricePerDay = rentalPricePerDay;
    }
    public double getRentalPricePerDay() {
        return rentalPricePerDay;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public String getMake() {
        return make;
    }

    public String getModel() {
        return model;
    }
}
