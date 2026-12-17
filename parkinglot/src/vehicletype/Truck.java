package vehicletype;

/**
 * A truck.
 *
 * <p>NOTE: the lot only creates car spots, so a truck can never be parked; the demo truck is
 * turned away.
 */
public class Truck extends Vehicle{
    public Truck(String licensePlate){
        super(licensePlate, VehicleType.TRUCK);
    }
}
