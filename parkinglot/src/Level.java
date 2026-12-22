import vehicletype.Vehicle;
import vehicletype.VehicleType;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * One floor of the parking lot: a fixed list of {@link ParkingSpot}s, scanned in order for
 * the first free spot that matches the vehicle type.
 *
 * <p>Thread-safety: {@link #parkVehicle} and {@link #unparkVehicle} are {@code synchronized}
 * on the level, so two vehicles cannot claim the same spot.
 */
public class Level {
    private final int floor;
    private final List<ParkingSpot> parkingSpots;

    /**
     * Creates a level with a fixed number of spots per vehicle type, numbered from 0.
     *
     * @param floor the floor number
     * @param spotsPerType how many spots to create for each type; missing types get none
     */
    public Level(int floor, Map<VehicleType, Integer> spotsPerType){
        this.floor  = floor;
        parkingSpots = new ArrayList<>();
        for(VehicleType type: VehicleType.values()){
            int numSpots = spotsPerType.getOrDefault(type, 0);
            for(int i=0;i<numSpots;i++){
                parkingSpots.add(new ParkingSpot(parkingSpots.size(), type));
            }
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
            System.out.println("Spot " + spot.getSpotNumber() + " (" + spot.getVehicleType() + "): " + (spot.isAvailable() ? "Available": "Occupied"));
        }
    }
}
