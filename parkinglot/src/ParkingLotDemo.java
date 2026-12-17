import vehicletype.Car;
import vehicletype.MotorCycle;
import vehicletype.Truck;
import vehicletype.Vehicle;

/**
 * Demo scenario for the parking lot: two levels, three vehicles parked, availability
 * printed, one car removed and availability printed again.
 *
 * <p>NOTE: the truck is turned away because all spots are car spots, and the return value of
 * {@code parkVehicle} is not checked, so the demo does not report it. The variable named
 * {@code motor} is actually a {@link Car}.
 */
public class ParkingLotDemo {
    public static void start(){
        ParkingLot parkingLot = ParkingLot.getInstance();
        parkingLot.addLevel(new Level(1, 100));
        parkingLot.addLevel(new Level(2, 80));

        Vehicle car = new Car("ABCD");
        Vehicle motor = new Car("XYZ");
        Vehicle truck = new Truck("jkl");

        parkingLot.parkVehicle(car);
        parkingLot.parkVehicle(motor);
        parkingLot.parkVehicle(truck);

        parkingLot.displayAvailability();

        parkingLot.unparkVehicle(car);
        parkingLot.displayAvailability();
    }
}
