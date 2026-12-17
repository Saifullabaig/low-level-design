import vehicletype.Vehicle;

import java.util.ArrayList;
import java.util.List;

/**
 * One floor of the parking lot: a fixed list of {@link ParkingSpot}s, scanned in order for
 * the first free spot that matches the vehicle type.
 *
 * <p>NOTE: every spot is created as a car spot (see {@link ParkingSpot}), so motorcycles and
 * trucks can never park on any level.
 *
 * <p>Thread-safety: {@link #parkVehicle} and {@link #unparkVehicle} are {@code synchronized}
 * on the level, so two vehicles cannot claim the same spot.
 */
public class Level {
    private final int floor;
    private final List<ParkingSpot> parkingSpots;

    public Level(int floor, int numSpots){
        this.floor  = floor;
        parkingSpots = new ArrayList<>(numSpots);
        for(int i=0;i<numSpots;i++){
            parkingSpots.add(new ParkingSpot(i));
        }
    }
    /**
     * Parks the vehicle in the first available spot of a matching type.
     *
     * @param vehicle the vehicle to park
     * @return {@code true} if a spot was found, {@code false} if the level has no free
     *         matching spot
     */
    public synchronized boolean parkVehicle(Vehicle vehicle){
        for(ParkingSpot spot: parkingSpots){
            if(spot.isAvailable() && spot.getVehicleType() == vehicle.getType()){
                spot.parkVehicle(vehicle);
                return true;
            }
        }
        return false;
    }
    /**
     * Frees the spot holding {@code vehicle}. Vehicles are matched with {@code equals}, which
     * {@link Vehicle} does not override, so this is an identity match.
     *
     * @param vehicle the vehicle leaving
     * @return {@code true} if the vehicle was parked on this level
     */
    public synchronized boolean unparkVehicle(Vehicle vehicle){
        for(ParkingSpot spot: parkingSpots){
            if(!spot.isAvailable() && spot.getParkedVehicle().equals(vehicle)){
                spot.unparkVehicle();
                return true;
            }
        }
        return false;
    }
    public void displayAvailability(){
        System.out.println("level "+floor+ " Availability");
        for(ParkingSpot spot: parkingSpots){
            System.out.println("Spot " + spot.getSpotNumber() + ": " + (spot.isAvailable() ? "Available": "Occupied"));
        }
    }
}
