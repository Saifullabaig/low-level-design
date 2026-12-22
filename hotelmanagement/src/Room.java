/**
 * A hotel room and the guardian of its own status.
 *
 * <p>Each transition method checks the current {@link RoomStatus} and either moves to the next
 * state or throws {@link IllegalStateException}, so an invalid sequence (for example checking
 * in to a room that was never booked) cannot corrupt the room's state. The methods are
 * {@code synchronized} so each check-and-set is atomic.
 */
public class Room {
    private final String id;
    private final RoomType roomType;
    private final double price;
    private RoomStatus status;

    public Room(String id, RoomType roomType, double price){
        this.id = id;
        this.roomType = roomType;
        this.price = price;
        this.status = RoomStatus.AVAILABLE;
    }

    /**
     * Transition {@code AVAILABLE -> BOOKED}.
     *
     * @throws IllegalStateException if the room is not available
     */
    public synchronized void book(){
        if(status == RoomStatus.AVAILABLE){
            status = RoomStatus.BOOKED;
        }else{
            throw new IllegalStateException("Room is not available to booking.");
        }
    }

    /**
     * Transition {@code BOOKED -> OCCUPIED}.
     *
     * @throws IllegalStateException if the room is not booked
     */
    public synchronized void checkIn(){
        if(status == RoomStatus.BOOKED){
            status = RoomStatus.OCCUPIED;
        }else{
            throw new IllegalStateException("Room is not booked.");
        }
    }
    /**
     * Transition {@code BOOKED -> AVAILABLE}, for a booking cancelled before check-in.
     *
     * @throws IllegalStateException if the room is not booked
     */
    public synchronized void cancelBooking(){
        if(status == RoomStatus.BOOKED){
            status = RoomStatus.AVAILABLE;
        }else{
            throw new IllegalStateException("Room is not booked.");
        }
    }
    /**
     * Transition {@code OCCUPIED -> AVAILABLE}.
     *
     * @throws IllegalStateException if the room is not occupied
     */
    public synchronized void checkOut() {
        if (status == RoomStatus.OCCUPIED) {
            status = RoomStatus.AVAILABLE;
        } else {
            throw new IllegalStateException("Room is not occupied.");
        }
    }

    public String getId() {
        return id;
    }

    public RoomType getRoomType() {
        return roomType;
    }

    public double getPrice() {
        return price;
    }

    public RoomStatus getStatus() {
        return status;
    }


}
