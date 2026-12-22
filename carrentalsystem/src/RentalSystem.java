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
     * Finds cars matching make and model (case-insensitive) that have no reservation
     * overlapping the requested dates.
     *
     * <p>The result is a snapshot: another customer may reserve a car before the caller does,
     * so {@link #makeReservation} checks again.
     *
     * @param make the car make
     * @param model the car model
     * @param startDate first day of the rental
     * @param endDate last day of the rental
     * @return matching cars, possibly empty
     * @throws IllegalArgumentException if {@code endDate} is before {@code startDate}
     */
    public List<Car> searchCars(String make, String model, LocalDate startDate, LocalDate endDate){
        requireValidRange(startDate, endDate);
        List<Car> availableCars = new ArrayList<>();
        for(Car car: cars.values()){
            if(car.getMake().equalsIgnoreCase(make) && car.getModel().equalsIgnoreCase(model) && isCarAvailable(car, startDate, endDate)){
                availableCars.add(car);
            }
        }
        return availableCars;
    }
    /**
     * Returns {@code false} if any existing reservation for {@code car} overlaps the requested
     * range. Both ends count, matching how {@link Reservation} charges, so a car due back on
     * a given day can be rented again from the next day.
     */
    private boolean isCarAvailable(Car car, LocalDate startDate, LocalDate endDate){
        for(Reservation reservation: reservations.values()){
            if(reservation.getCar().equals(car)){
                if(!startDate.isAfter(reservation.getEndDate()) && !endDate.isBefore(reservation.getStartDate())){
                    return false;
                }
            }
        }
        return true;
    }
    private static void requireValidRange(LocalDate startDate, LocalDate endDate){
        if(endDate.isBefore(startDate)){
            throw new IllegalArgumentException("End date must not be before start date.");
        }
    }
    /**
     * Reserves {@code car} for the given dates if no existing reservation overlaps them.
     *
     * @param customer the renter
     * @param car the car to reserve
     * @param startDate first day of the rental
     * @param endDate last day of the rental
     * @return the new reservation, or {@code null} if the car is already booked for an
     *         overlapping period
     * @throws IllegalArgumentException if {@code endDate} is before {@code startDate}
     */
    public synchronized Reservation makeReservation(Customer customer, Car car, LocalDate startDate, LocalDate endDate) {
        requireValidRange(startDate, endDate);
        if (isCarAvailable(car, startDate, endDate)) {
            String reservationId = generateReservationId();
            Reservation reservation = new Reservation(reservationId, customer, car, startDate, endDate);
            reservations.put(reservationId, reservation);
            return reservation;
        }
        return null;
    }

    /**
     * Removes a reservation, which frees its dates and leaves the car's other reservations
     * in place. Unknown IDs are ignored.
     *
     * @param reservationId the reservation to cancel
     */
    public synchronized void cancelReservation(String reservationId) {
        reservations.remove(reservationId);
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
