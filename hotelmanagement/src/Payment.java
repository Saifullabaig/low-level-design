/**
 * Strategy interface for settling a bill at check-out.
 *
 * <p>{@link HotelManagementSystem#checkOut(String, Payment)} accepts any implementation
 * ({@link CardPayment}, {@link CashPayment}), so the caller chooses the payment method per
 * stay.
 */
public interface Payment {
    /**
     * Charges {@code amount}.
     *
     * @param amount the amount to charge
     * @return {@code true} if the payment succeeded
     */
    boolean processPayment(double amount);
}
