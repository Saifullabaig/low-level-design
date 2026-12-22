package vehicletype;

/** A motorcycle; parks in {@link VehicleType#MOTORCYCLE} spots. */
public class MotorCycle extends Vehicle{
    public MotorCycle(String licensePlate){
        super(licensePlate, VehicleType.MOTORCYCLE);
    }
}
