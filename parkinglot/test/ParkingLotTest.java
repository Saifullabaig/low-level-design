import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import vehicletype.Car;
import vehicletype.MotorCycle;
import vehicletype.Truck;
import vehicletype.Vehicle;
import vehicletype.VehicleType;

import java.util.Map;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ParkingLotTest {
    private static final int RACE_ROUNDS = 10_000;

    private static Level levelWithOneOfEach(int floor) {
        return new Level(floor, Map.of(VehicleType.CAR, 1, VehicleType.MOTORCYCLE, 1, VehicleType.TRUCK, 1));
    }

    @Test
    void everyVehicleTypeCanPark() {
        Level level = levelWithOneOfEach(1);
        assertTrue(level.parkVehicle(new Car("C1")));
        assertTrue(level.parkVehicle(new MotorCycle("M1")));
        assertTrue(level.parkVehicle(new Truck("T1")));
    }

    @Test
    void vehicleOnlyTakesASpotOfItsOwnType() {
        Level level = levelWithOneOfEach(1);
        assertTrue(level.parkVehicle(new Truck("T1")));
        assertFalse(level.parkVehicle(new Truck("T2")), "car and motorcycle spots are free but do not fit");
        assertTrue(level.parkVehicle(new Car("C1")));
    }

    @Test
    void unparkingFreesTheSpot() {
        Level level = levelWithOneOfEach(1);
        Vehicle car = new Car("C1");
        assertFalse(level.unparkVehicle(car));
        assertTrue(level.parkVehicle(car));
        assertTrue(level.unparkVehicle(car));
        assertTrue(level.parkVehicle(new Car("C2")));
    }

    @Test
    void spotRejectsTheWrongTypeAndASecondVehicle() {
        ParkingSpot spot = new ParkingSpot(1, VehicleType.MOTORCYCLE);
        assertThrows(IllegalArgumentException.class, () -> spot.parkVehicle(new Car("C1")));
        spot.parkVehicle(new MotorCycle("M1"));
        assertThrows(IllegalArgumentException.class, () -> spot.parkVehicle(new MotorCycle("M2")));
    }

    /** The only test that uses the singleton lot, so its levels are not shared with others. */
    @Test
    void lotFallsThroughToTheNextLevel() {
        ParkingLot lot = ParkingLot.getInstance();
        lot.addLevel(levelWithOneOfEach(1));
        lot.addLevel(levelWithOneOfEach(2));
        Vehicle second = new Truck("T2");

        assertTrue(lot.parkVehicle(new Truck("T1")));
        assertTrue(lot.parkVehicle(second));
        assertFalse(lot.parkVehicle(new Truck("T3")));
        assertTrue(lot.unparkVehicle(second));
        assertTrue(lot.parkVehicle(new Truck("T3")));
    }

    @Test
    @Timeout(20)
    void twoTrucksRacingForTheLastTruckSpot() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            for (int i = 0; i < RACE_ROUNDS; i++) {
                Level level = levelWithOneOfEach(1);
                CyclicBarrier start = new CyclicBarrier(2);
                Future<Boolean> first = pool.submit(() -> {
                    start.await();
                    return level.parkVehicle(new Truck("T1"));
                });
                Future<Boolean> second = pool.submit(() -> {
                    start.await();
                    return level.parkVehicle(new Truck("T2"));
                });
                assertEquals(1, (first.get() ? 1 : 0) + (second.get() ? 1 : 0), "exactly one truck must win");
            }
        } finally {
            pool.shutdownNow();
        }
    }
}
