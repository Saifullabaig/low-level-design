import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Central service of the hotel design: registers guests and rooms and drives the reservation
 * lifecycle (book, check in, check out, cancel).
 *
 * <p>Patterns: lazily initialised Singleton ({@code synchronized} {@link #getInstance()}) and
 * the client of the {@link Payment} Strategy, chosen by the caller at check-out. Room state
 * is enum-driven: {@link Room} validates its own {@link RoomStatus} transitions.
 *
 * <p>Thread-safety: guests, rooms and reservations are held in {@link ConcurrentHashMap}s,
 * and every lifecycle operation is {@code synchronized} on this instance, so a room cannot be
 * double-booked and a reservation cannot be checked out twice.
 */
public class HotelManagementSystem {
    private static HotelManagementSystem instance;
    private final Map<String, Guest> guests;
    private final Map<String, Room> rooms;
    private final Map<String, Reservation> reservations;

    private HotelManagementSystem(){
        guests = new ConcurrentHashMap<>();
        rooms = new ConcurrentHashMap<>();
        reservations = new ConcurrentHashMap<>();
    }

    public static synchronized HotelManagementSystem getInstance(){
        if(instance == null){
            instance = new HotelManagementSystem();
        }
        return instance;
    }
    public void addGuest(Guest guest){
        guests.put(guest.getId(), guest);
    }
    public Guest getGuest(String guestId) {
        return guests.get(guestId);
    }
    public void addRoom(Room room){
        rooms.put(room.getId(), room);
    }
    public Room getRoom(String roomId){
        return rooms.get(roomId);
    }
    /**
     * Books {@code room} for the guest if it is currently available.
     *
     * <p>NOTE: availability is the room's current status, not a date-range check, so a room
     * can hold at most one reservation at a time regardless of dates.
     *
     * @param guest the guest
     * @param room the room to book
     * @param checkInDate arrival date
     * @param checkOutDate departure date
     * @return the confirmed reservation, or {@code null} if the room is not available
     */
    public synchronized Reservation bookRoom(Guest guest, Room room, LocalDate checkInDate, LocalDate checkOutDate){
        if(room.getStatus() == RoomStatus.AVAILABLE){
            room.book();
            String reservationId = generateReservationId();
            Reservation reservation = new Reservation(reservationId, guest, room, checkInDate, checkOutDate);
            reservations.put(reservationId, reservation);
            return reservation;
        }
        return null;
    }
    /**
     * Cancels and removes a reservation before check-in. Unknown IDs are ignored.
     *
     * @param reservationId the reservation to cancel
     * @throws IllegalStateException if the guest has already checked in
     */
    public synchronized void cancelReservation(String reservationId){
        Reservation reservation = reservations.get(reservationId);
        if(reservation != null){
            reservation.cancel();
            reservations.remove(reservationId);
        }
    }
    /**
     * Checks the guest in, moving the room from {@code BOOKED} to {@code OCCUPIED}.
     *
     * @param reservationId the reservation being checked in
     * @throws IllegalStateException if the reservation does not exist or is not confirmed
     */
    public synchronized void checkIn(String reservationId){
        Reservation reservation = reservations.get(reservationId);
        if(reservation != null && reservation.getStatus() == ReservationStatus.CONFIRMED){
            reservation.getRoom().checkIn();
        }else{
            throw new IllegalStateException("Invalid reservation or reservation not confirmed.");
        }
    }
    /**
     * Charges the stay and checks the guest out.
     *
     * <p>The bill is nightly rate times the number of nights between check-in and check-out
     * dates. On successful payment the room becomes {@code AVAILABLE} and the reservation is
     * removed (its status stays {@code CONFIRMED}).
     *
     * @param reservationId the reservation being checked out
     * @param payment the payment strategy used to settle the bill
     * @throws IllegalStateException if the reservation does not exist or is not confirmed,
     *         or if payment fails
     */
    public synchronized void checkOut(String reservationId, Payment payment){
        Reservation reservation = reservations.get(reservationId);
        if(reservation!=null && reservation.getStatus() == ReservationStatus.CONFIRMED){
            Room room = reservation.getRoom();
            double amount = room.getPrice() * ChronoUnit.DAYS.between(reservation.getCheckInDate(), reservation.getCheckOutDate());
            if(payment.processPayment(amount)){
                room.checkOut();
                reservations.remove(reservationId);
            }else{
                throw new IllegalStateException("Payment Failed.");
            }
        }else{
            throw new IllegalStateException("Invalid reservation or reservation not confirmed.");
        }

    }
    private String generateReservationId() {
        // Generate a unique reservation ID
        return "RES" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
