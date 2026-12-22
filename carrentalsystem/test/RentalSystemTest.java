import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RentalSystemTest {
    private static final LocalDate DAY_1 = LocalDate.of(2030, 1, 1);

    private final RentalSystem rentalSystem = RentalSystem.getInstance();
    private final Customer customer = new Customer("Test", "test@example.com", "DL1");
    private Car car;

    /** The system is a singleton, so each test works on a car of its own. */
    @BeforeEach
    void addCar() {
        car = new Car("Toyota", "Camry", 2022, "TEST-1", 50.0);
        rentalSystem.addCar(car);
    }

    @AfterEach
    void removeCar() {
        rentalSystem.removeCar(car);
    }

    private static LocalDate day(int n) {
        return DAY_1.plusDays(n - 1);
    }

    private List<Car> search(int from, int to) {
        return rentalSystem.searchCars("toyota", "CAMRY", day(from), day(to));
    }

    private Reservation reserve(int from, int to) {
        return rentalSystem.makeReservation(customer, car, day(from), day(to));
    }

    @Test
    void searchMatchesMakeAndModelIgnoringCase() {
        assertEquals(List.of(car), search(1, 3));
        assertTrue(rentalSystem.searchCars("Toyota", "Corolla", day(1), day(3)).isEmpty());
    }

    @Test
    void searchHidesACarOnlyForTheDatesItIsReserved() {
        assertNotNull(reserve(5, 8));

        assertTrue(search(7, 10).isEmpty(), "overlaps the end");
        assertTrue(search(6, 7).isEmpty(), "inside the reservation");
        assertTrue(search(1, 20).isEmpty(), "contains the reservation");
        assertEquals(List.of(car), search(1, 4), "before the reservation");
        assertEquals(List.of(car), search(9, 12), "after the reservation");
    }

    @Test
    void overlappingReservationIsRejected() {
        assertNotNull(reserve(5, 8));
        assertNull(reserve(7, 10));
        assertNotNull(reserve(9, 10));
    }

    @Test
    void sameDayRentalCannotBeBookedTwice() {
        assertNotNull(reserve(1, 1));
        assertNull(reserve(1, 1));
        assertNull(reserve(1, 3));
    }

    @Test
    void cancellingOneReservationKeepsTheOthers() {
        Reservation first = reserve(1, 3);
        assertNotNull(reserve(10, 12));

        rentalSystem.cancelReservation(first.getReservationId());

        assertEquals(List.of(car), search(1, 3));
        assertTrue(search(10, 12).isEmpty());
        assertNull(reserve(11, 13));
    }

    @Test
    void endBeforeStartIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> reserve(3, 1));
        assertThrows(IllegalArgumentException.class, () -> search(3, 1));
    }

    @Test
    void priceCountsBothStartAndEndDay() {
        assertEquals(150.0, reserve(1, 3).getTotalPrice());
    }
}
