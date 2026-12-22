import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HotelManagementSystemTest {
    private static final LocalDate ARRIVAL = LocalDate.of(2030, 1, 1);

    private final HotelManagementSystem hotel = HotelManagementSystem.getInstance();
    private final Guest guest = new Guest("G1", "Test", "test@example.com", "1");
    private Room room;

    @BeforeEach
    void setUp() {
        room = new Room("R1", RoomType.SINGLE, 100.0);
    }

    private Reservation book() {
        return hotel.bookRoom(guest, room, ARRIVAL, ARRIVAL.plusDays(3));
    }

    @Test
    void stayMovesTheRoomThroughItsLifecycle() {
        Reservation reservation = book();
        assertEquals(RoomStatus.BOOKED, room.getStatus());
        hotel.checkIn(reservation.getId());
        assertEquals(RoomStatus.OCCUPIED, room.getStatus());

        double[] charged = new double[1];
        hotel.checkOut(reservation.getId(), amount -> {
            charged[0] = amount;
            return true;
        });
        assertEquals(300.0, charged[0], "three nights");
        assertEquals(RoomStatus.AVAILABLE, room.getStatus());
    }

    @Test
    void bookedRoomCannotBeBookedAgain() {
        assertNotNull(book());
        assertNull(book());
    }

    @Test
    void cancellingBeforeCheckInFreesTheRoom() {
        Reservation reservation = book();
        hotel.cancelReservation(reservation.getId());

        assertEquals(ReservationStatus.CANCELLED, reservation.getStatus());
        assertEquals(RoomStatus.AVAILABLE, room.getStatus());
        assertNotNull(book(), "the room can be booked again");
    }

    @Test
    void cancellingAfterCheckInIsRejectedAndChangesNothing() {
        Reservation reservation = book();
        hotel.checkIn(reservation.getId());

        assertThrows(IllegalStateException.class, () -> hotel.cancelReservation(reservation.getId()));
        assertEquals(ReservationStatus.CONFIRMED, reservation.getStatus());
        assertEquals(RoomStatus.OCCUPIED, room.getStatus());
        hotel.checkOut(reservation.getId(), new CashPayment());
    }

    @Test
    void cancelledReservationCannotBeCheckedIn() {
        Reservation reservation = book();
        hotel.cancelReservation(reservation.getId());
        assertThrows(IllegalStateException.class, () -> hotel.checkIn(reservation.getId()));
    }

    @Test
    void failedPaymentKeepsTheGuestCheckedIn() {
        Reservation reservation = book();
        hotel.checkIn(reservation.getId());
        assertThrows(IllegalStateException.class, () -> hotel.checkOut(reservation.getId(), amount -> false));
        assertEquals(RoomStatus.OCCUPIED, room.getStatus());
    }
}
