import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Central service of the car rental design: owns the car fleet and all reservations, and
 * coordinates search, reservation and payment.
 *
 * <p>Patterns: Singleton (lazily created via a {@code synchronized} {@link #getInstance()}),
 * and the client of the {@link PaymentProcessor} Strategy. The processor is currently fixed
 * to {@link CreditCardPaymentProcessor} in the constructor.
 *
 * <p>Thread-safety: cars and reservations live in {@link ConcurrentHashMap}s.
 * {@link #makeReservation} and {@link #cancelReservation} are {@code synchronized} so the
 * availability check and the insert happen atomically, preventing two overlapping
 * reservations for the same car.
 */
public class RentalSystem {
    private static RentalSystem instance;
    private final Map<String, Car> cars;
    private final Map<String, Reservation> reservations;
    private final PaymentProcessor paymentProcessor;

    private RentalSystem(){
        cars = new ConcurrentHashMap<>();
        reservations = new ConcurrentHashMap<>();
        paymentProcessor = new CreditCardPaymentProcessor();
    }
    public static synchronized RentalSystem getInstance(){
        if(instance == null){
            instance = new RentalSystem();
        }
        return instance;
    }
    public void addCar(Car car){
        cars.put(car.getLicensePlate(), car);
    }
    public void removeCar(Car car){
        cars.remove(car.getLicensePlate());
    }
    /**
     * Finds cars matching make and model (case-insensitive) that are currently available.
     *
     * <p>NOTE: {@code startDate} and {@code endDate} are ignored. Search filters on the
     * {@link Car#isAvailable()} flag, so a car reserved for any period is hidden from every
     * search, and a car that is free today is shown even if it is booked for the requested
     * dates. {@link #makeReservation} still performs the real date-overlap check.
     *
     * @param make the car make
     * @param model the car model
     * @param startDate requested start date (currently unused)
     * @param endDate requested end date (currently unused)
     * @return matching cars, possibly empty
     */
    public List<Car> searchCars(String make, String model, LocalDate startDate, LocalDate endDate){
        List<Car> availableCars = new ArrayList<>();
        for(Car car: cars.values()){
            if(car.getMake().equalsIgnoreCase(make) && car.getModel().equalsIgnoreCase(model) && car.isAvailable()){
                availableCars.add(car);
            }
        }
        return availableCars;
    }
    /**
     * Returns {@code false} if any existing reservation for {@code car} overlaps the requested
     * range. Ranges that merely touch (one ends on the day the other starts) do not overlap.
     */
    private boolean isCarAvailable(Car car, LocalDate startDate, LocalDate endDate){
        for(Reservation reservation: reservations.values()){
            if(reservation.getCar().equals(car)){
                if(startDate.isBefore(reservation.getEndDate()) && endDate.isAfter(reservation.getStartDate())){
                    return false;
                }
            }
        }
        return true;
    }
    /**
     * Reserves {@code car} for the given dates if no existing reservation overlaps them, and
     * marks the car unavailable.
     *
     * @param customer the renter
     * @param car the car to reserve
     * @param startDate first day of the rental
     * @param endDate last day of the rental
     * @return the new reservation, or {@code null} if the car is already booked for an
     *         overlapping period
     */
    public synchronized Reservation makeReservation(Customer customer, Car car, LocalDate startDate, LocalDate endDate) {
        if (isCarAvailable(car, startDate, endDate)) {
            String reservationId = generateReservationId();
            Reservation reservation = new Reservation(reservationId, customer, car, startDate, endDate);
            reservations.put(reservationId, reservation);
            car.setAvailable(false);
            return reservation;
        }
        return null;
    }

    /**
     * Removes a reservation and marks its car available again. Unknown IDs are ignored.
     *
     * <p>NOTE: the car is marked available even if it still has other, non-overlapping
     * reservations, because {@code available} is a single flag rather than per-date state.
     *
     * @param reservationId the reservation to cancel
     */
    public synchronized void cancelReservation(String reservationId) {
        Reservation reservation = reservations.remove(reservationId);
        if (reservation != null) {
            reservation.getCar().setAvailable(true);
        }
    }

    /**
     * Charges the reservation's total price through the configured payment strategy.
     *
     * @param reservation the reservation to pay for
     * @return {@code true} if payment succeeded
     */
    public boolean processPayment(Reservation reservation) {
        return paymentProcessor.processPayment(reservation.getTotalPrice());
    }

    private String generateReservationId() {
        return "RES" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
