package vehicletype;

/** A truck; parks in {@link VehicleType#TRUCK} spots. */
public class Truck extends Vehicle{
    public Truck(String licensePlate){
        super(licensePlate, VehicleType.TRUCK);
    }
}
