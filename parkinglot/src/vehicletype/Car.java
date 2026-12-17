package vehicletype;

/** A car; parks in {@link VehicleType#CAR} spots. */
public class Car extends Vehicle{
    public Car(String licensePlate){
        super(licensePlate, VehicleType.CAR);
    }
}
