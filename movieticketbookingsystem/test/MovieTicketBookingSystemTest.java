import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MovieTicketBookingSystemTest {
    private static final int RACE_ROUNDS = 2_000;

    private final MovieTicketBookingSystem system = MovieTicketBookingSystem.getInstance();
    private final User alice = new User("U1", "Alice", "alice@example.com");
    private final User bob = new User("U2", "Bob", "bob@example.com");
    private Seat a1;
    private Seat a2;
    private Show show;

    @BeforeEach
    void setUp() {
        a1 = new Seat("A1", 1, 1, SeatType.NORMAL, 10.0, SeatStatus.AVAILABLE);
        a2 = new Seat("A2", 1, 2, SeatType.PREMIUM, 15.0, SeatStatus.AVAILABLE);
        Movie movie = new Movie("M1", "Film", "A film", 120);
        Theater theater = new Theater("T1", "Cinema", "Pune", List.of());
        LocalDateTime start = LocalDateTime.of(2030, 1, 1, 18, 0);
        show = new Show("S1", movie, theater, start, start.plusHours(2), Map.of("A1", a1, "A2", a2));
    }

    @Test
    void bookingMarksSeatsAndAddsUpThePrice() {
        Booking booking = system.bookTickets(alice, show, List.of(a1, a2));
        assertEquals(25.0, booking.getTotalPrice());
        assertEquals(BookingStatus.PENDING, booking.getStatus());
        assertEquals(SeatStatus.BOOKED, a1.getStatus());
        assertEquals(SeatStatus.BOOKED, a2.getStatus());
    }

    @Test
    void bookingIsAllOrNothing() {
        assertNotNull(system.bookTickets(alice, show, List.of(a2)));
        assertNull(system.bookTickets(bob, show, List.of(a1, a2)));
        assertEquals(SeatStatus.AVAILABLE, a1.getStatus());
    }

    @Test
    void unknownSeatIsRejected() {
        Seat other = new Seat("Z9", 9, 9, SeatType.NORMAL, 10.0, SeatStatus.AVAILABLE);
        assertNull(system.bookTickets(alice, show, List.of(other)));
    }

    @Test
    void cancellingReleasesTheSeats() {
        Booking booking = system.bookTickets(alice, show, List.of(a1));
        system.confirmBooking(booking.getId());
        assertEquals(BookingStatus.CONFIRMED, booking.getStatus());

        system.cancelBooking(booking.getId());
        assertEquals(BookingStatus.CANCELLED, booking.getStatus());
        assertNotNull(system.bookTickets(bob, show, List.of(a1)));
    }

    @Test
    void cancellingTwiceDoesNotReleaseSomeoneElsesSeat() {
        Booking booking = system.bookTickets(alice, show, List.of(a1));
        system.cancelBooking(booking.getId());
        assertNotNull(system.bookTickets(bob, show, List.of(a1)));

        system.cancelBooking(booking.getId());
        assertEquals(SeatStatus.BOOKED, a1.getStatus());
    }

    @Test
    @Timeout(20)
    void twoUsersRacingForTheLastSeat() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            for (int i = 0; i < RACE_ROUNDS; i++) {
                a1.setStatus(SeatStatus.AVAILABLE);
                CyclicBarrier start = new CyclicBarrier(2);
                Future<Booking> first = pool.submit(() -> {
                    start.await();
                    return system.bookTickets(alice, show, List.of(a1));
                });
                Future<Booking> second = pool.submit(() -> {
                    start.await();
                    return system.bookTickets(bob, show, List.of(a1));
                });
                assertTrue((first.get() == null) != (second.get() == null), "exactly one booking must win");
            }
        } finally {
            pool.shutdownNow();
        }
    }
}
