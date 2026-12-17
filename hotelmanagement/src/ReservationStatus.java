/**
 * Lifecycle of a {@link Reservation}. A reservation starts {@code CONFIRMED} and can only move
 * to {@code CANCELLED}; check-out removes it from the system without changing its status.
 */
public enum ReservationStatus {
    CONFIRMED,
    CANCELLED
}
