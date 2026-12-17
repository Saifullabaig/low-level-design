import vehicletype.Vehicle;

import java.util.ArrayList;
import java.util.List;

/**
 * The parking lot as a whole: an ordered list of {@link Level}s, tried from first to last
 * when parking.
 *
 * <p>Pattern: lazily initialised Singleton ({@code synchronized} {@link #getInstance()}).
 *
 * <p>Thread-safety: locking is delegated to each {@link Level}. The level list is a plain
 * {@link ArrayList}, so levels should be added before the lot is used concurrently.
 */
public class ParkingLot {
    private static ParkingLot instance;
    private final List<Level> levels;

    private ParkingLot(){
        levels = new ArrayList<>();
    }

    public static synchronized ParkingLot getInstance() {
        if(instance == null){
            instance = new ParkingLot();
        }
        return instance;
    }

    public void addLevel(Level level){
        levels.add(level);
    }
    /**
     * Parks the vehicle on the first level with a free matching spot.
     *
     * @param vehicle the vehicle to park
     * @return {@code true} if parked, {@code false} if the lot is full for that vehicle type
     */
    public boolean parkVehicle(Vehicle vehicle){
        for(Level level: levels){
            if(level.parkVehicle(vehicle)){
                return true;
            }
        }
        return false;
    }
    /**
     * Removes the vehicle from whichever level it is parked on.
     *
     * @param vehicle the vehicle leaving
     * @return {@code true} if the vehicle was found and removed
     */
    public boolean unparkVehicle(Vehicle vehicle){
        for(Level level: levels){
            if(level.unparkVehicle(vehicle)){
                return true;
            }
        }
        return false;
    }
    public void displayAvailability(){
        for(Level level: levels){
            level.displayAvailability();
        }
    }
}
