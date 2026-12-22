import vehicletype.Car;
import vehicletype.MotorCycle;
import vehicletype.Truck;
import vehicletype.Vehicle;
import vehicletype.VehicleType;

import java.util.Map;

/**
 * Demo scenario for the parking lot: two small levels, one vehicle of each type parked, a
 * second truck turned away because the only truck spot is taken, then let in once it is free.
 */
public class ParkingLotDemo {
    public static void start(){
        ParkingLot parkingLot = ParkingLot.getInstance();
        parkingLot.addLevel(new Level(1, Map.of(VehicleType.CAR, 3, VehicleType.MOTORCYCLE, 2)));
        parkingLot.addLevel(new Level(2, Map.of(VehicleType.CAR, 2, VehicleType.TRUCK, 1)));

        Vehicle truck = new Truck("TRUCK-1");
        Vehicle secondTruck = new Truck("TRUCK-2");

        park(parkingLot, new Car("CAR-1"));
        park(parkingLot, new MotorCycle("BIKE-1"));
        park(parkingLot, truck);
        park(parkingLot, secondTruck);

        parkingLot.displayAvailability();

        parkingLot.unparkVehicle(truck);
        System.out.println(truck.getLicensePlate() + " left");
        park(parkingLot, secondTruck);

        parkingLot.displayAvailability();
    }

    private static void park(ParkingLot parkingLot, Vehicle vehicle){
        boolean parked = parkingLot.parkVehicle(vehicle);
        System.out.println(vehicle.getLicensePlate() + (parked ? " parked" : " turned away: no free " + vehicle.getType() + " spot"));
    }
}
