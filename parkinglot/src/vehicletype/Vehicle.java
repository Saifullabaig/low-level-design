package vehicletype;

/**
 * Base class of the inheritance-based vehicle hierarchy ({@link Car}, {@link MotorCycle},
 * {@link Truck}). Each subclass only fixes its {@link VehicleType}, which is what
 * {@code ParkingSpot} matches against.
 *
 * <p>{@code equals}/{@code hashCode} are not overridden, so two vehicles with the same
 * licence plate are different vehicles to the lot.
 */
public abstract class Vehicle {
    protected String licensePlate;
    protected VehicleType type;

    public Vehicle(String licensePlate, VehicleType type){
        this.licensePlate = licensePlate;
        this.type = type;
    }
    public String getLicensePlate(){
        return licensePlate;
    }
    public VehicleType getType(){
        return type;
    }
}
