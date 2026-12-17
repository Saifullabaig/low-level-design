/**
 * Lifecycle of a {@link Room}: {@code AVAILABLE -> BOOKED -> OCCUPIED -> AVAILABLE}.
 * {@link Room} enforces the allowed transitions.
 */
public enum RoomStatus {
    AVAILABLE,
    BOOKED,
    OCCUPIED
}
