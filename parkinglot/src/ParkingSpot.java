import vehicletype.Vehicle;
import vehicletype.VehicleType;

/**
 * A single parking spot that accepts one vehicle of its {@link VehicleType} at a time.
 *
 * <p>NOTE: the constructor hard-codes {@link VehicleType#CAR}; there is no way to create a
 * motorcycle or truck spot, so only cars can park anywhere in the lot.
 *
 * <p>Park, unpark and the availability check are {@code synchronized} on the spot.
 * {@link #getParkedVehicle()} is not, but it is only called while the owning {@link Level}
 * lock is held.
 */
public class ParkingSpot {
    private final int spotNumber;
    private final VehicleType vehicleType;
    private Vehicle parkedVehicle;

    public ParkingSpot(int spotNumber) {
        this.spotNumber = spotNumber;
        this.vehicleType = VehicleType.CAR;
    }

    public synchronized boolean isAvailable(){
        return parkedVehicle == null;
    }
    /**
     * Occupies the spot with {@code vehicle}.
     *
     * @param vehicle the vehicle to park
     * @throws IllegalArgumentException if the spot is occupied or the vehicle type does not
     *         match the spot type
     */
    public synchronized void parkVehicle(Vehicle vehicle){
        if(isAvailable() && vehicle.getType() == vehicleType){
            parkedVehicle = vehicle;
        }else{
            throw new IllegalArgumentException("Invalid vehicle type or spot already occupied.");
        }
    }
    public synchronized void unparkVehicle(){
        parkedVehicle = null;
    }
    public VehicleType getVehicleType(){
        return vehicleType;
    }
    public Vehicle getParkedVehicle(){
        return parkedVehicle;
    }
    public int getSpotNumber(){
        return spotNumber;
    }
}
