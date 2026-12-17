package vehicletype;

/**
 * A motorcycle.
 *
 * <p>NOTE: the lot only creates car spots, so a motorcycle can never be parked.
 */
public class MotorCycle extends Vehicle{
    public MotorCycle(String licensePlate){
        super(licensePlate, VehicleType.MOTORCYCLE);
    }
}
