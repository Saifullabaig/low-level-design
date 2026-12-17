import java.util.List;

/**
 * A user's reservation of one or more seats for a {@link Show}.
 *
 * <p>Created {@link BookingStatus#PENDING} by
 * {@link MovieTicketBookingSystem#bookTickets}; the system later moves it to
 * {@code CONFIRMED} or {@code CANCELLED}. The total price is fixed at creation as the sum of
 * the seats' prices.
 *
 * <p>Status changes are made only from the booking system's {@code synchronized} methods; the
 * setter itself is not synchronized.
 */
public class Booking {
    private final String id;
    private final User user;
    private final Show show;
    private final List<Seat> seats;
    private final double totalPrice;
    private BookingStatus status;

    public Booking(String id, User user, Show show, List<Seat> seats, double totalPrice, BookingStatus status) {
        this.id = id;
        this.user = user;
        this.show = show;
        this.seats = seats;
        this.totalPrice = totalPrice;
        this.status = status;
    }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public Show getShow() {
        return show;
    }

    public List<Seat> getSeats() {
        return seats;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public BookingStatus getStatus() {
        return status;
    }
}
