import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Demo scenario for movie ticket booking: one user books two seats, a second user is rejected
 * for asking for one of them, then gets it after the first booking is cancelled.
 */
public class MovieTicketBookingDemo {
    public static void run() {
        MovieTicketBookingSystem bookingSystem = MovieTicketBookingSystem.getInstance();

        // Create a movie, a theater and a show with three seats
        Movie movie = new Movie("M1", "The Long Night", "A demo film", 120);
        Theater theater = new Theater("T1", "City Cinema", "Pune", List.of());
        Seat a1 = new Seat("A1", 1, 1, SeatType.NORMAL, 10.0, SeatStatus.AVAILABLE);
        Seat a2 = new Seat("A2", 1, 2, SeatType.NORMAL, 10.0, SeatStatus.AVAILABLE);
        Seat a3 = new Seat("A3", 1, 3, SeatType.PREMIUM, 15.0, SeatStatus.AVAILABLE);
        LocalDateTime startTime = LocalDateTime.now().plusDays(1);
        Show show = new Show("S1", movie, theater, startTime,
                startTime.plusMinutes(movie.getDurationInMinutes()), Map.of("A1", a1, "A2", a2, "A3", a3));

        bookingSystem.addMovie(movie);
        bookingSystem.addTheater(theater);
        bookingSystem.addShow(show);

        User john = new User("U1", "John Doe", "john@example.com");
        User jane = new User("U2", "Jane Smith", "jane@example.com");

        // Book and confirm two seats
        System.out.println("Booking for " + movie.getTitle());
        Booking johnsBooking = bookingSystem.bookTickets(john, show, List.of(a1, a2));
        bookingSystem.confirmBooking(johnsBooking.getId());
        System.out.println("John booked A1 and A2 for $" + johnsBooking.getTotalPrice() + ": " + johnsBooking.getStatus());

        // A2 is taken, so the whole request fails and A3 stays free
        Booking rejected = bookingSystem.bookTickets(jane, show, List.of(a2, a3));
        System.out.println("Jane asked for A2 and A3: " + (rejected == null ? "rejected" : "booked") + ", A3 is " + a3.getStatus());

        // Cancelling releases the seats
        bookingSystem.cancelBooking(johnsBooking.getId());
        System.out.println("John's booking is now " + johnsBooking.getStatus());
        Booking janesBooking = bookingSystem.bookTickets(jane, show, List.of(a2, a3));
        System.out.println("Jane booked A2 and A3 for $" + janesBooking.getTotalPrice() + ": " + janesBooking.getStatus());
    }
}
