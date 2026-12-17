import java.security.PublicKey;
import java.util.List;
import java.util.Map;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;


/**
 * Central service of the movie ticket design: catalogue of movies, theaters and shows, and
 * the booking workflow (book, confirm, cancel).
 *
 * <p>Pattern: lazily initialised Singleton ({@code synchronized} {@link #getInstance()}).
 *
 * <p>Thread-safety: {@link #bookTickets}, {@link #confirmBooking} and {@link #cancelBooking}
 * are {@code synchronized} on this instance, so the check-all-seats-then-mark-booked
 * sequence is atomic and two users can never book the same seat. Shows and bookings are held
 * in {@link ConcurrentHashMap}s and booking IDs use an {@link AtomicLong} counter. The movie
 * and theater lists are plain {@link ArrayList}s and are not safe for concurrent writes.
 */
public class MovieTicketBookingSystem {
    private static MovieTicketBookingSystem instance;
    private final List<Movie> movies;
    private final List<Theater> theaters;
    private final Map<String, Show> shows;
    private final Map<String, Booking> bookings;

    private static final String BOOKING_ID_PREFIX = "BKG";
    private static final AtomicLong bookingCounter = new AtomicLong(0);

    private MovieTicketBookingSystem() {
        movies = new ArrayList<>();
        theaters = new ArrayList<>();
        shows = new ConcurrentHashMap<>();
        bookings = new ConcurrentHashMap<>();
    }

    public static synchronized MovieTicketBookingSystem getInstance(){
        if(instance == null){
            instance = new MovieTicketBookingSystem();
        }
        return instance;
    }
    public void addMovie(Movie movie) {
        movies.add(movie);
    }

    public void addTheater(Theater theater) {
        theaters.add(theater);
    }

    public void addShow(Show show) {
        shows.put(show.getId(), show);
    }

    public List<Movie> getMovies() {
        return movies;
    }

    public List<Theater> getTheaters() {
        return theaters;
    }

    public Show getShow(String showId) {
        return shows.get(showId);
    }

    /**
     * Books all of {@code selectedSeats} for {@code show}, or none of them.
     *
     * <p>Seats are matched by ID against the show's own seat map, so the caller may pass
     * {@code Seat} objects from any source. The booking total is the sum of the selected
     * seats' prices.
     *
     * @param user the customer
     * @param show the show to book
     * @param selectedSeats the seats requested
     * @return a {@link BookingStatus#PENDING} booking, or {@code null} if any seat is unknown
     *         to the show or already booked
     */
    public synchronized Booking bookTickets(User user, Show show, List<Seat> selectedSeats){
        if(areSeatsAvailable(show, selectedSeats)){
            markSeatsAsBooked(show, selectedSeats);
            double totalPrice = calculateTotalPrice(selectedSeats);
            String bookingId = generateBookingId();
            Booking booking = new Booking(bookingId, user, show, selectedSeats, totalPrice, BookingStatus.PENDING);
            bookings.put(bookingId, booking);
            return booking;
        }
        return null;
    }
    /** All-or-nothing check: every requested seat must exist in the show and be available. */
    private boolean areSeatsAvailable(Show show, List<Seat> selectedSeats){
        for(Seat seat: selectedSeats){
            Seat showSeat = show.getSeats().get(seat.getId());
            if(showSeat == null || showSeat.getStatus() != SeatStatus.AVAILABLE){
                return false;
            }
        }
        return true;
    }
    private void markSeatsAsBooked(Show show, List<Seat> selectedSeats){
        for(Seat seat: selectedSeats){
            Seat showSeat = show.getSeats().get(seat.getId());
            showSeat.setStatus(SeatStatus.BOOKED);
        }
    }
    private double calculateTotalPrice(List<Seat> selectedSeats){
        return selectedSeats.stream().mapToDouble(Seat::getPrice).sum();
    }
    private String generateBookingId() {
        long bookingNumber = bookingCounter.incrementAndGet();
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        return BOOKING_ID_PREFIX + timestamp + String.format("%06d", bookingNumber);
    }

    /**
     * Moves a pending booking to {@code CONFIRMED}. Unknown IDs and non-pending bookings are
     * ignored.
     *
     * <p>NOTE: payment and confirmation messaging are not implemented.
     *
     * @param bookingId the booking to confirm
     */
    public synchronized void confirmBooking(String bookingId) {
        Booking booking = bookings.get(bookingId);
        if (booking != null && booking.getStatus() == BookingStatus.PENDING) {
            booking.setStatus(BookingStatus.CONFIRMED);
            // Process payment and send confirmation
            // ...
        }
    }
    /**
     * Cancels a pending or confirmed booking and releases its seats. Unknown IDs and
     * already-cancelled bookings are ignored, so cancelling twice is safe.
     *
     * <p>NOTE: refunds and notifications are not implemented.
     *
     * @param bookingId the booking to cancel
     */
    public synchronized void cancelBooking(String bookingId) {
        Booking booking = bookings.get(bookingId);
        if (booking != null && booking.getStatus() != BookingStatus.CANCELLED) {
            booking.setStatus(BookingStatus.CANCELLED);
            markSeatsAsAvailable(booking.getShow(), booking.getSeats());
            // Process refund and send cancellation notification
            // ...
        }
    }

    private void markSeatsAsAvailable(Show show, List<Seat> seats) {
        for (Seat seat : seats) {
            Seat showSeat = show.getSeats().get(seat.getId());
            showSeat.setStatus(SeatStatus.AVAILABLE);
        }
    }
}
