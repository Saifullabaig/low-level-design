/**
 * Lifecycle of a {@link Booking}: {@code PENDING -> CONFIRMED}, and either of those
 * {@code -> CANCELLED}. Cancelling releases the booked seats.
 */
public enum BookingStatus {
    PENDING,
    CONFIRMED,
    CANCELLED
}
