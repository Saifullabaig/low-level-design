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
     * Cancels a confirmed reservation and releases its room.
     *
     * <p>NOTE: the room is released via {@link Room#checkOut()}, which only accepts an
     * {@code OCCUPIED} room. Cancelling a reservation whose guest has not yet checked in
     * (room still {@code BOOKED}) therefore throws {@link IllegalStateException} from the
     * room, after this reservation has already been marked {@code CANCELLED}.
     *
     * @throws IllegalStateException if the reservation is not confirmed, or if the room is
     *         not occupied (see note)
     */
    public synchronized void cancel(){
        if(status == ReservationStatus.CONFIRMED){
            status = ReservationStatus.CANCELLED;
            room.checkOut();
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
