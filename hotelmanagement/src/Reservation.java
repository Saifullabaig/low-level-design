import java.time.LocalDate;

/**
 * A guest's booking of a room for a date range.
 *
 * <p>Created {@link ReservationStatus#CONFIRMED} by
 * {@link HotelManagementSystem#bookRoom}; the only status change it supports is
 * {@link #cancel()}.
 */
public class Reservation {
    private final String id;
    private final Guest guest;
    private final Room room;
    private final LocalDate checkInDate;
    private final LocalDate checkOutDate;
    private ReservationStatus status;

    public Reservation(String id, Guest guest, Room room, LocalDate checkInDate, LocalDate checkOutDate){
        this.id = id;
        this.guest = guest;
        this.room = room;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.status = ReservationStatus.CONFIRMED;
    }

    /**
     * Cancels a confirmed reservation and releases its room. Only possible before check-in;
     * after that the guest has to check out. If the room refuses, the reservation keeps its
     * status.
     *
     * @throws IllegalStateException if the reservation is not confirmed, or if the guest has
     *         already checked in
     */
    public synchronized void cancel(){
        if(status == ReservationStatus.CONFIRMED){
            room.cancelBooking();
            status = ReservationStatus.CANCELLED;
        }else{
            throw new IllegalStateException("Reservation is not confirmed");
        }
    }

    public String getId() {
        return id;
    }

    public Guest getGuest() {
        return guest;
    }

    public Room getRoom() {
        return room;
    }

    public LocalDate getCheckInDate() {
        return checkInDate;
    }

    public LocalDate getCheckOutDate() {
        return checkOutDate;
    }

    public ReservationStatus getStatus() {
        return status;
    }
}
